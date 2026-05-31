package com.devinsights.service;

import com.devinsights.ai.AIService;
import com.devinsights.dto.*;
import com.devinsights.entity.*;
import com.devinsights.repository.*;
import com.devinsights.metrics.MetricsEngine;
import com.devinsights.rules.RuleEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    @Autowired
    private DeveloperRepository developerRepository;

    @Autowired
    private IssueRepository issueRepository;

    @Autowired
    private PullRequestRepository pullRequestRepository;

    @Autowired
    private ProductionBugRepository productionBugRepository;

    @Autowired
    private AIInsightRepository aiInsightRepository;

    @Autowired
    private MetricsEngine metricsEngine;

    @Autowired
    private RuleEngine ruleEngine;

    @Autowired
    private AIService aiService;

    @Transactional
    public DeveloperDashboardDTO getDashboardData(Long developerId) {
        Developer developer = developerRepository.findById(developerId)
                .orElseThrow(() -> new RuntimeException("Developer profile not found with id: " + developerId));

        // 1. Calculate live metrics
        DeveloperMetricsDTO metrics = metricsEngine.calculateMetrics(developerId, developer.getName());

        // 2. Evaluate rule engine recommendations
        List<Recommendation> recommendations = ruleEngine.runRules(metrics);

        // 3. Obtain AI Insight (fetch cached or generate if missing/old)
        Optional<AIInsight> cachedInsight = aiInsightRepository.findFirstByDeveloperIdOrderByCreatedAtDesc(developerId);
        AIInsight aiInsight;
        
        if (cachedInsight.isEmpty() || cachedInsight.get().getCreatedAt().isBefore(LocalDateTime.now().minusHours(24))) {
            String ruleFindings = recommendations.stream()
                    .filter(r -> "PENDING".equals(r.getStatus()) || "IN_PROGRESS".equals(r.getStatus()))
                    .map(Recommendation::getDescription)
                    .collect(Collectors.joining("\n"));
            if (ruleFindings.isEmpty()) {
                ruleFindings = "No issues detected. Adherence to all SLA metrics is optimal.";
            }
            aiInsight = aiService.generateInsight(metrics, ruleFindings);
        } else {
            aiInsight = cachedInsight.get();
        }

        // 4. Calculate monthly trends for the last 6 months
        List<MonthlyTrendDTO> trends = calculateMonthlyTrends(developerId);

        // 5. Generate Root Cause Timeline
        List<TimelineItemDTO> timeline = generateRootCauseTimeline(developerId);

        return DeveloperDashboardDTO.builder()
                .developerId(developerId)
                .developerName(developer.getName())
                .developerTeam(developer.getTeam())
                .developerRole(developer.getRole())
                .metrics(metrics)
                .recommendations(recommendations)
                .aiInsight(aiInsight)
                .trends(trends)
                .rootCauseTimeline(timeline)
                .build();
    }

    private List<MonthlyTrendDTO> calculateMonthlyTrends(Long developerId) {
        List<MonthlyTrendDTO> trends = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();

        List<Issue> issues = issueRepository.findByDeveloperId(developerId);
        List<PullRequest> pullRequests = pullRequestRepository.findByDeveloperId(developerId);
        List<ProductionBug> bugs = productionBugRepository.findByDeveloperId(developerId);

        // Calculate for the last 6 months
        for (int i = 5; i >= 0; i--) {
            LocalDateTime monthStart = now.minusMonths(i).withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime monthEnd = monthStart.plusMonths(1);

            String monthName = monthStart.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);

            // Completed issues in this month
            List<Issue> monthIssues = issues.stream()
                    .filter(issue -> "COMPLETED".equalsIgnoreCase(issue.getStatus())
                            && issue.getCompletedDate() != null
                            && !issue.getCompletedDate().isBefore(monthStart)
                            && issue.getCompletedDate().isBefore(monthEnd))
                    .toList();

            // Merged PRs in this month
            List<PullRequest> monthPRs = pullRequests.stream()
                    .filter(pr -> pr.getMergedDate() != null
                            && !pr.getMergedDate().isBefore(monthStart)
                            && pr.getMergedDate().isBefore(monthEnd))
                    .toList();

            // Production bugs in this month
            List<ProductionBug> monthBugs = bugs.stream()
                    .filter(bug -> !bug.getReportedDate().isBefore(monthStart)
                            && bug.getReportedDate().isBefore(monthEnd))
                    .toList();

            // Cycle time for this month
            double avgCycleTime = 0.0;
            List<Issue> validIssues = monthIssues.stream().filter(issue -> issue.getInProgressDate() != null).toList();
            if (!validIssues.isEmpty()) {
                double totalSeconds = validIssues.stream()
                        .mapToDouble(issue -> Duration.between(issue.getInProgressDate(), issue.getCompletedDate()).getSeconds())
                        .sum();
                avgCycleTime = (totalSeconds / validIssues.size()) / (24 * 3600);
            }

            // Lead time for this month
            double avgLeadTime = 0.0;
            if (!monthPRs.isEmpty()) {
                double totalSeconds = monthPRs.stream()
                        .mapToDouble(pr -> Duration.between(pr.getOpenedDate(), pr.getMergedDate()).getSeconds())
                        .sum();
                avgLeadTime = (totalSeconds / monthPRs.size()) / (24 * 3600);
            }

            // Bug rate for this month
            double bugRate = 0.0;
            if (!monthIssues.isEmpty()) {
                bugRate = ((double) monthBugs.size() / monthIssues.size()) * 100.0;
            } else if (!monthBugs.isEmpty()) {
                bugRate = 100.0;
            }

            // Simple Health Score mapping for historical tracking
            double score = 100.0;
            if (avgLeadTime > 2) score -= Math.min(25, ((avgLeadTime - 2) / 10.0) * 25);
            if (avgCycleTime > 3) score -= Math.min(25, ((avgCycleTime - 3) / 10.0) * 25);
            score -= Math.min(30, (bugRate / 20.0) * 30);
            
            // Format values
            avgCycleTime = Math.round(avgCycleTime * 10.0) / 10.0;
            avgLeadTime = Math.round(avgLeadTime * 10.0) / 10.0;
            bugRate = Math.round(bugRate * 10.0) / 10.0;
            score = Math.round(score * 10.0) / 10.0;

            trends.add(MonthlyTrendDTO.builder()
                    .month(monthName)
                    .cycleTimeDays(avgCycleTime)
                    .leadTimeDays(avgLeadTime)
                    .bugRatePercent(bugRate)
                    .completedIssuesCount(monthIssues.size())
                    .mergedPRsCount(monthPRs.size())
                    .productionBugsCount(monthBugs.size())
                    .healthScore(score)
                    .build());
        }

        return trends;
    }

    private List<TimelineItemDTO> generateRootCauseTimeline(Long developerId) {
        List<TimelineItemDTO> timeline = new ArrayList<>();

        List<Issue> issues = issueRepository.findByDeveloperId(developerId);
        List<PullRequest> pullRequests = pullRequestRepository.findByDeveloperId(developerId);
        List<ProductionBug> bugs = productionBugRepository.findByDeveloperId(developerId);

        // 1. Add Bugs to timeline
        for (ProductionBug bug : bugs) {
            timeline.add(TimelineItemDTO.builder()
                    .eventType("BUG")
                    .title("Production Defect Reported")
                    .description("Defect reported: '" + bug.getTitle() + "'. Escaped code requires bug fix and regression tests.")
                    .timestamp(bug.getReportedDate())
                    .impact("HIGH")
                    .build());
        }

        // 2. Add slow Pull Requests (merge took > 5 days)
        for (PullRequest pr : pullRequests) {
            if (pr.getMergedDate() != null) {
                long days = Duration.between(pr.getOpenedDate(), pr.getMergedDate()).toDays();
                if (days > 5) {
                    timeline.add(TimelineItemDTO.builder()
                            .eventType("SLOW_PR")
                            .title("Long PR Review Cycle")
                            .description("PR '" + pr.getTitle() + "' took " + days + " days to review and merge. Review bottleneck detected.")
                            .timestamp(pr.getMergedDate())
                            .impact("MEDIUM")
                            .build());
                }
            }
        }

        // 3. Add slow Issues (cycle time > 7 days)
        for (Issue issue : issues) {
            if (issue.getCompletedDate() != null && issue.getInProgressDate() != null) {
                long days = Duration.between(issue.getInProgressDate(), issue.getCompletedDate()).toDays();
                if (days > 7) {
                    timeline.add(TimelineItemDTO.builder()
                            .eventType("SLOW_ISSUE")
                            .title("Slow Task Resolution")
                            .description("Task '" + issue.getTitle() + "' took " + days + " days in progress before completion.")
                            .timestamp(issue.getCompletedDate())
                            .impact("HIGH")
                            .build());
                }
            }
        }

        // Sort by timestamp descending
        timeline.sort((t1, t2) -> t2.getTimestamp().compareTo(t1.getTimestamp()));

        // Limit to latest 15 events
        return timeline.stream().limit(15).toList();
    }
}
