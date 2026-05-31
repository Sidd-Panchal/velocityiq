package com.devinsights.rules;

import com.devinsights.dto.DeveloperMetricsDTO;
import com.devinsights.entity.Recommendation;
import com.devinsights.repository.RecommendationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class RuleEngine {

    @Autowired
    private RecommendationRepository recommendationRepository;

    @Transactional
    public List<Recommendation> runRules(DeveloperMetricsDTO metrics) {
        Long devId = metrics.getDeveloperId();
        List<Recommendation> currentRecs = recommendationRepository.findByDeveloperId(devId);
        List<Recommendation> activeRulesResult = new ArrayList<>();

        // Rule 1: Lead Time > 10 days
        evaluateRule(
            devId, "LEAD_TIME",
            metrics.getLeadTimeDays() > 10.0,
            "Break large PRs into smaller changes. Average lead time of " + metrics.getLeadTimeDays() + " days exceeds the target threshold of 10 days.",
            "MEDIUM",
            currentRecs,
            activeRulesResult
        );

        // Rule 2: Cycle Time > 14 days
        evaluateRule(
            devId, "CYCLE_TIME",
            metrics.getCycleTimeDays() > 14.0,
            "Reduce task size and remove blockers earlier. Average task cycle time of " + metrics.getCycleTimeDays() + " days exceeds the target threshold of 14 days.",
            "HIGH",
            currentRecs,
            activeRulesResult
        );

        // Rule 3: Bug Rate > 15%
        evaluateRule(
            devId, "BUG_RATE",
            metrics.getBugRatePercent() > 15.0,
            "Increase test coverage and review quality. A production bug rate of " + metrics.getBugRatePercent() + "% exceeds the target threshold of 15%.",
            "HIGH",
            currentRecs,
            activeRulesResult
        );

        // Rule 4: Deployment Frequency < 4
        evaluateRule(
            devId, "DEPLOYMENT_FREQUENCY",
            metrics.getDeploymentFrequencyPerMonth() < 4.0,
            "Improve CI/CD automation and deployment triggers. Team successful deployment rate is " + metrics.getDeploymentFrequencyPerMonth() + " per month, target is at least 4.",
            "MEDIUM",
            currentRecs,
            activeRulesResult
        );

        // Rule 5: PR Throughput < 10
        evaluateRule(
            devId, "PR_THROUGHPUT",
            metrics.getPrThroughputPerMonth() < 10.0,
            "Review workflow bottlenecks. Merged pull requests count is " + metrics.getPrThroughputPerMonth() + " per month, target is at least 10.",
            "LOW",
            currentRecs,
            activeRulesResult
        );

        // Mark previously active rules that are no longer violated as RESOLVED
        for (Recommendation oldRec : currentRecs) {
            boolean remainsActive = activeRulesResult.stream()
                    .anyMatch(r -> r.getRuleName().equals(oldRec.getRuleName()));
            if (!remainsActive && !"RESOLVED".equals(oldRec.getStatus())) {
                oldRec.setStatus("RESOLVED");
                recommendationRepository.save(oldRec);
                activeRulesResult.add(oldRec);
            }
        }

        return activeRulesResult;
    }

    private void evaluateRule(
            Long devId, String ruleName, boolean isViolated, String description, String priority,
            List<Recommendation> existingRecs, List<Recommendation> resultList) {

        Optional<Recommendation> match = existingRecs.stream()
                .filter(r -> r.getRuleName().equals(ruleName))
                .findFirst();

        if (isViolated) {
            if (match.isPresent()) {
                Recommendation rec = match.get();
                // If it was resolved, re-open it
                if ("RESOLVED".equals(rec.getStatus())) {
                    rec.setStatus("PENDING");
                    rec.setCreatedAt(LocalDateTime.now());
                }
                // Keep description updated
                rec.setDescription(description);
                recommendationRepository.save(rec);
                resultList.add(rec);
            } else {
                Recommendation newRec = Recommendation.builder()
                        .developerId(devId)
                        .ruleName(ruleName)
                        .description(description)
                        .priority(priority)
                        .status("PENDING")
                        .createdAt(LocalDateTime.now())
                        .build();
                recommendationRepository.save(newRec);
                resultList.add(newRec);
            }
        } else {
            // Not violated: if it exists, mark it as RESOLVED
            if (match.isPresent()) {
                Recommendation rec = match.get();
                if (!"RESOLVED".equals(rec.getStatus())) {
                    rec.setStatus("RESOLVED");
                    recommendationRepository.save(rec);
                }
                resultList.add(rec);
            }
        }
    }
}
