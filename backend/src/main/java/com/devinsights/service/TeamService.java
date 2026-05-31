package com.devinsights.service;

import com.devinsights.dto.*;
import com.devinsights.entity.*;
import com.devinsights.repository.*;
import com.devinsights.metrics.MetricsEngine;
import com.devinsights.ai.OpenRouterClient;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.*;

@Service
public class TeamService {

    private static final Logger log = LoggerFactory.getLogger(TeamService.class);

    @Value("${openrouter.api.key}")
    private String apiKey;

    @Autowired
    private DeveloperRepository developerRepository;

    @Autowired
    private DeploymentRepository deploymentRepository;

    @Autowired
    private MetricsEngine metricsEngine;

    @Autowired
    private OpenRouterClient openRouterClient;

    @Autowired
    private DashboardService dashboardService;

    @Transactional
    public TeamSummaryDTO getTeamSummary(String teamName) {
        String targetTeam = (teamName == null || teamName.trim().isEmpty()) ? "Alpha Team" : teamName;
        List<Developer> developers = developerRepository.findByTeam(targetTeam);

        if (developers.isEmpty()) {
            throw new RuntimeException("No developers found for team: " + targetTeam);
        }

        List<DeveloperHealthSummaryDTO> devSummaries = new ArrayList<>();
        double totalHealth = 0.0;
        double totalLeadTime = 0.0;
        double totalCycleTime = 0.0;
        double totalBugRate = 0.0;
        int totalIssues = 0;
        int totalPRs = 0;
        int totalBugs = 0;

        List<String> bottlenecks = new ArrayList<>();

        for (Developer dev : developers) {
            DeveloperMetricsDTO devMetrics = metricsEngine.calculateMetrics(dev.getId(), dev.getName());
            
            devSummaries.add(DeveloperHealthSummaryDTO.builder()
                    .developerId(dev.getId())
                    .name(dev.getName())
                    .role(dev.getRole())
                    .healthScore(devMetrics.getHealthScore())
                    .leadTimeDays(devMetrics.getLeadTimeDays())
                    .cycleTimeDays(devMetrics.getCycleTimeDays())
                    .bugRatePercent(devMetrics.getBugRatePercent())
                    .completedIssuesCount(devMetrics.getCompletedIssuesCount())
                    .mergedPRsCount(devMetrics.getMergedPRsCount())
                    .build());

            totalHealth += devMetrics.getHealthScore();
            totalLeadTime += devMetrics.getLeadTimeDays();
            totalCycleTime += devMetrics.getCycleTimeDays();
            totalBugRate += devMetrics.getBugRatePercent();
            
            totalIssues += devMetrics.getCompletedIssuesCount();
            totalPRs += devMetrics.getMergedPRsCount();
            totalBugs += devMetrics.getProductionBugsCount();

            // Identify individual bottlenecks
            if (devMetrics.getBugRatePercent() > 15.0) {
                bottlenecks.add(String.format("Quality Alert: %s has an elevated production bug rate of %.1f%%.", dev.getName(), devMetrics.getBugRatePercent()));
            }
            if (devMetrics.getCycleTimeDays() > 10.0) {
                bottlenecks.add(String.format("Velocity Alert: %s's task cycle time of %.1f days exceeds the target threshold.", dev.getName(), devMetrics.getCycleTimeDays()));
            }
            if (devMetrics.getLeadTimeDays() > 10.0) {
                bottlenecks.add(String.format("Deployment Pipeline: %s has a high Lead Time of %.1f days, indicating blockages in PR reviews.", dev.getName(), devMetrics.getLeadTimeDays()));
            }
        }

        int devCount = developers.size();
        double avgHealth = totalHealth / devCount;
        double avgLeadTime = totalLeadTime / devCount;
        double avgCycleTime = totalCycleTime / devCount;
        double avgBugRate = totalBugRate / devCount;

        // Compile monthly team health trends
        List<TeamTrendPointDTO> healthTrends = calculateTeamTrends(developers);

        // Standard team bottlenecks if empty
        if (bottlenecks.isEmpty()) {
            bottlenecks.add("No critical workflow bottlenecks identified. Team velocity is optimal.");
        }

        // Round values
        avgHealth = Math.round(avgHealth * 10.0) / 10.0;
        avgLeadTime = Math.round(avgLeadTime * 10.0) / 10.0;
        avgCycleTime = Math.round(avgCycleTime * 10.0) / 10.0;
        avgBugRate = Math.round(avgBugRate * 10.0) / 10.0;

        // Create AI team summary (call LLM or use local generator)
        String aiTeamSummary = generateTeamSummary(targetTeam, avgHealth, avgLeadTime, avgCycleTime, avgBugRate, bottlenecks);

        return TeamSummaryDTO.builder()
                .teamName(targetTeam)
                .teamHealthScore(avgHealth)
                .averageLeadTimeDays(avgLeadTime)
                .averageCycleTimeDays(avgCycleTime)
                .averageBugRatePercent(avgBugRate)
                .totalCompletedIssues(totalIssues)
                .totalMergedPRs(totalPRs)
                .totalProductionBugs(totalBugs)
                .developers(devSummaries)
                .healthTrends(healthTrends)
                .bottlenecks(bottlenecks)
                .aiTeamSummary(aiTeamSummary)
                .build();
    }

    private List<TeamTrendPointDTO> calculateTeamTrends(List<Developer> developers) {
        List<TeamTrendPointDTO> trends = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        // Query deployments globally
        List<Deployment> deployments = deploymentRepository.findByStatus("SUCCESS");

        // Aggregate developer trend lines
        List<List<MonthlyTrendDTO>> devTrendsList = new ArrayList<>();
        for (Developer dev : developers) {
            devTrendsList.add(dashboardService.getDashboardData(dev.getId()).getTrends());
        }

        // Loop over the last 6 months (aligned with DashboardService's trends)
        for (int i = 5; i >= 0; i--) {
            LocalDateTime monthStart = now.minusMonths(i).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime monthEnd = monthStart.plusMonths(1);
            String monthName = monthStart.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);

            long monthDeployments = deployments.stream()
                    .filter(d -> !d.getDeploymentDate().isBefore(monthStart) && d.getDeploymentDate().isBefore(monthEnd))
                    .count();

            double monthHealthSum = 0.0;
            int bugSum = 0;
            int issueSum = 0;
            int prSum = 0;
            int monthIndex = 5 - i; // map to trends list index

            for (List<MonthlyTrendDTO> devTrends : devTrendsList) {
                if (monthIndex < devTrends.size()) {
                    MonthlyTrendDTO mt = devTrends.get(monthIndex);
                    monthHealthSum += mt.getHealthScore();
                    bugSum += mt.getProductionBugsCount();
                    issueSum += mt.getCompletedIssuesCount();
                    prSum += mt.getMergedPRsCount();
                }
            }

            double avgHealth = monthHealthSum / developers.size();
            avgHealth = Math.round(avgHealth * 10.0) / 10.0;

            trends.add(TeamTrendPointDTO.builder()
                    .month(monthName)
                    .averageHealthScore(avgHealth)
                    .deploymentCount((int) monthDeployments)
                    .bugCount(bugSum)
                    .completedIssuesCount(issueSum)
                    .mergedPRsCount(prSum)
                    .build());
        }

        return trends;
    }

    private String generateTeamSummary(
            String teamName, double healthScore, double avgLeadTime, double avgCycleTime, double avgBugRate, List<String> bottlenecks) {

        if (apiKey == null || apiKey.trim().isEmpty()) {
            return generateLocalTeamSummary(teamName, healthScore, avgLeadTime, avgCycleTime, avgBugRate, bottlenecks);
        }

        String systemPrompt = "You are a Senior Engineering Director and SDLC operations analyst.\n" +
                "Write a concise (max 120 words), professional executive summary summarizing the team's operational health, major bottlenecks, and overall recommendations.";

        String userPrompt = String.format(
                "Summarize team health for: %s\n" +
                "Average Health Score: %.1f/100\n" +
                "Average Lead Time: %.1f days\n" +
                "Average Cycle Time: %.1f days\n" +
                "Average Bug Rate: %.1f%%\n" +
                "Identified Bottlenecks:\n%s",
                teamName, healthScore, avgLeadTime, avgCycleTime, avgBugRate, String.join("\n", bottlenecks)
        );

        try {
            return openRouterClient.getCompletion(systemPrompt, userPrompt);
        } catch (Exception e) {
            log.warn("Failed to get team summary from AI, running local builder. Error: {}", e.getMessage());
            return generateLocalTeamSummary(teamName, healthScore, avgLeadTime, avgCycleTime, avgBugRate, bottlenecks);
        }
    }

    private String generateLocalTeamSummary(
            String teamName, double healthScore, double avgLeadTime, double avgCycleTime, double avgBugRate, List<String> bottlenecks) {
        
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Executive Summary for %s: Operational Health is rated at %.1f/100. ", teamName, healthScore));

        if (healthScore >= 80.0) {
            sb.append("The team displays exemplary delivery velocity and quality. Adherence to standard pull request and testing guidelines is very high across all members.");
        } else if (healthScore >= 60.0) {
            sb.append("Operational metrics indicate stable overall performance, but there are specific areas needing minor refinement. ");
            if (avgBugRate > 10.0) {
                sb.append("The primary challenge is quality assurance, with production defects exceeding target levels. Focused peer code review is highly recommended.");
            } else {
                sb.append("The primary bottleneck relates to delivery cycle speed, driven by large PR scope and prolonged staging approvals.");
            }
        } else {
            sb.append("The team health metrics indicate a critical performance backlog. Delivery cycles are delayed, and escape defects are high. ");
            sb.append("Immediate management actions are required to deconstruct task scopes and enforce CI/CD deployment rules.");
        }

        return sb.toString();
    }
}
