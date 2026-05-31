package com.devinsights.metrics;

import com.devinsights.dto.DeveloperMetricsDTO;
import com.devinsights.entity.Deployment;
import com.devinsights.entity.Issue;
import com.devinsights.entity.PullRequest;
import com.devinsights.entity.ProductionBug;
import com.devinsights.repository.DeploymentRepository;
import com.devinsights.repository.IssueRepository;
import com.devinsights.repository.PullRequestRepository;
import com.devinsights.repository.ProductionBugRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Component
public class MetricsEngine {

    @Autowired
    private IssueRepository issueRepository;

    @Autowired
    private PullRequestRepository pullRequestRepository;

    @Autowired
    private DeploymentRepository deploymentRepository;

    @Autowired
    private ProductionBugRepository productionBugRepository;

    public DeveloperMetricsDTO calculateMetrics(Long developerId, String developerName) {
        List<Issue> issues = issueRepository.findByDeveloperId(developerId);
        List<PullRequest> pullRequests = pullRequestRepository.findByDeveloperId(developerId);
        List<ProductionBug> bugs = productionBugRepository.findByDeveloperId(developerId);
        List<Deployment> deployments = deploymentRepository.findByStatus("SUCCESS");

        // 1. Cycle Time Calculation
        List<Issue> completedIssues = issues.stream()
                .filter(i -> "COMPLETED".equalsIgnoreCase(i.getStatus()) 
                        && i.getInProgressDate() != null 
                        && i.getCompletedDate() != null)
                .toList();

        double averageCycleTimeDays = 0.0;
        if (!completedIssues.isEmpty()) {
            double totalCycleTimeSeconds = completedIssues.stream()
                    .mapToDouble(i -> Duration.between(i.getInProgressDate(), i.getCompletedDate()).getSeconds())
                    .sum();
            double avgSeconds = totalCycleTimeSeconds / completedIssues.size();
            averageCycleTimeDays = avgSeconds / (24 * 3600);
        }

        // 2. Lead Time for Changes Calculation
        List<PullRequest> mergedPRs = pullRequests.stream()
                .filter(pr -> pr.getMergedDate() != null)
                .toList();

        double averageLeadTimeDays = 0.0;
        int leadTimePRCount = 0;
        if (!mergedPRs.isEmpty()) {
            double totalLeadTimeSeconds = 0.0;
            for (PullRequest pr : mergedPRs) {
                // Find earliest deployment after PR merge
                LocalDateTime mergeTime = pr.getMergedDate();
                Deployment nextDeployment = deployments.stream()
                        .filter(d -> !d.getDeploymentDate().isBefore(mergeTime))
                        .min((d1, d2) -> d1.getDeploymentDate().compareTo(d2.getDeploymentDate()))
                        .orElse(null);

                if (nextDeployment != null) {
                    totalLeadTimeSeconds += Duration.between(pr.getOpenedDate(), nextDeployment.getDeploymentDate()).getSeconds();
                    leadTimePRCount++;
                } else {
                    // Fallback to merge duration if no production deployment was recorded afterwards
                    totalLeadTimeSeconds += Duration.between(pr.getOpenedDate(), pr.getMergedDate()).getSeconds();
                    leadTimePRCount++;
                }
            }
            if (leadTimePRCount > 0) {
                averageLeadTimeDays = (totalLeadTimeSeconds / leadTimePRCount) / (24 * 3600);
            }
        }

        // 3. Bug Rate Calculation
        int completedCount = completedIssues.size();
        int bugsCount = bugs.size();
        double bugRatePercent = 0.0;
        if (completedCount > 0) {
            bugRatePercent = ((double) bugsCount / completedCount) * 100.0;
        } else if (bugsCount > 0) {
            bugRatePercent = 100.0;
        }

        // 4. Deployment Frequency (Deployments per month / in the last 30 days)
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        long deploymentsLast30Days = deployments.stream()
                .filter(d -> d.getDeploymentDate().isAfter(thirtyDaysAgo))
                .count();
        double deploymentFrequencyPerMonth = (double) deploymentsLast30Days;

        // 5. PR Throughput (Merged Pull Requests in last 30 days)
        long prsMergedLast30Days = mergedPRs.stream()
                .filter(pr -> pr.getMergedDate().isAfter(thirtyDaysAgo))
                .count();
        double prThroughputPerMonth = (double) prsMergedLast30Days;

        // 6. Productivity Health Score Calculation
        double healthScore = calculateHealthScore(
                averageLeadTimeDays,
                averageCycleTimeDays,
                bugRatePercent,
                deploymentFrequencyPerMonth,
                prThroughputPerMonth
        );

        // Format to 1 decimal place
        averageLeadTimeDays = Math.round(averageLeadTimeDays * 10.0) / 10.0;
        averageCycleTimeDays = Math.round(averageCycleTimeDays * 10.0) / 10.0;
        bugRatePercent = Math.round(bugRatePercent * 10.0) / 10.0;
        healthScore = Math.round(healthScore * 10.0) / 10.0;

        return DeveloperMetricsDTO.builder()
                .developerId(developerId)
                .developerName(developerName)
                .leadTimeDays(averageLeadTimeDays)
                .cycleTimeDays(averageCycleTimeDays)
                .bugRatePercent(bugRatePercent)
                .deploymentFrequencyPerMonth(deploymentFrequencyPerMonth)
                .prThroughputPerMonth(prThroughputPerMonth)
                .healthScore(healthScore)
                .completedIssuesCount(completedCount)
                .mergedPRsCount(mergedPRs.size())
                .productionBugsCount(bugsCount)
                .build();
    }

    private double calculateHealthScore(double leadTime, double cycleTime, double bugRate, double deployFreq, double prThroughput) {
        // Lead Time Score (0-100): Target <= 2 days, Max 14 days
        double leadTimeScore = 100.0;
        if (leadTime > 2) {
            leadTimeScore = Math.max(0, 100 - ((leadTime - 2) / (14 - 2)) * 100);
        }
        if (leadTime == 0 && prThroughput == 0) {
            leadTimeScore = 50.0; // neutral if no data
        }

        // Cycle Time Score (0-100): Target <= 3 days, Max 14 days
        double cycleTimeScore = 100.0;
        if (cycleTime > 3) {
            cycleTimeScore = Math.max(0, 100 - ((cycleTime - 3) / (14 - 3)) * 100);
        }
        if (cycleTime == 0) {
            cycleTimeScore = 50.0;
        }

        // Bug Rate Score (0-100): Target 0%, Max 25%
        double bugRateScore = Math.max(0, 100 - (bugRate / 25.0) * 100);

        // Deployment Frequency Score (0-100): Target >= 8 per month, Min 0
        double deployScore = Math.min(100, (deployFreq / 8.0) * 100);

        // PR Throughput Score (0-100): Target >= 8 per month, Min 0
        double throughputScore = Math.min(100, (prThroughput / 8.0) * 100);

        // Weights:
        // Lead Time: 25%
        // Cycle Time: 25%
        // Bug Rate: 20%
        // Deployment Frequency: 15%
        // PR Throughput: 15%
        return (leadTimeScore * 0.25) +
               (cycleTimeScore * 0.25) +
               (bugRateScore * 0.20) +
               (deployScore * 0.15) +
               (throughputScore * 0.15);
    }
}
