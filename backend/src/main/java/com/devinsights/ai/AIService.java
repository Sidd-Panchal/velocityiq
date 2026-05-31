package com.devinsights.ai;

import com.devinsights.dto.DeveloperMetricsDTO;
import com.devinsights.entity.AIInsight;
import com.devinsights.repository.AIInsightRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AIService {

    private static final Logger log = LoggerFactory.getLogger(AIService.class);

    @Value("${openrouter.api.key}")
    private String apiKey;

    @Autowired
    private OpenRouterClient openRouterClient;

    @Autowired
    private AIInsightRepository aiInsightRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Transactional
    public AIInsight generateInsight(DeveloperMetricsDTO metrics, String ruleFindings) {
        Long devId = metrics.getDeveloperId();
        String devName = metrics.getDeveloperName();

        // Check if API Key is configured. If not, bypass directly to Mock generator to avoid delay
        if (apiKey == null || apiKey.trim().isEmpty()) {
            log.info("OpenRouter key not set. Using local rule-based AI analysis fallback for developer: {}", devName);
            AIInsight fallback = generateLocalFallback(metrics, ruleFindings);
            return aiInsightRepository.save(fallback);
        }

        String systemPrompt = "You are a Senior Engineering Manager and SDLC Productivity Expert.\n" +
                "You analyze software developer metrics and generate highly professional productivity insights.\n" +
                "You must strictly output JSON in the following format and nothing else:\n" +
                "{\n" +
                "  \"summary\": \"Executive summary of the developer's productivity trend\",\n" +
                "  \"rootCauses\": [\"Root cause 1\", \"Root cause 2\"],\n" +
                "  \"risks\": [\"Risk 1\", \"Risk 2\"],\n" +
                "  \"recommendations\": [\"Recommendation 1\", \"Recommendation 2\"],\n" +
                "  \"priority\": \"LOW | MEDIUM | HIGH\"\n" +
                "}\n" +
                "Do not include any conversational text or explanation outside the JSON block. Do not put markdown blocks like ```json around your response if possible, just raw JSON. If you do use markdown, make sure it is clean.";

        String userPrompt = String.format(
                "Analyze the following metrics for developer:\n" +
                "Developer: %s\n" +
                "Lead Time: %.1f days\n" +
                "Cycle Time: %.1f days\n" +
                "Bug Rate: %.1f%%\n" +
                "Deployment Frequency: %.1f deployments/month\n" +
                "PR Throughput: %.1f PRs/month\n\n" +
                "Rule Engine Findings:\n%s\n\n" +
                "Please evaluate likely root causes, risks, impact, and actionable recommendations based on these numbers.",
                devName, metrics.getLeadTimeDays(), metrics.getCycleTimeDays(), metrics.getBugRatePercent(),
                metrics.getDeploymentFrequencyPerMonth(), metrics.getPrThroughputPerMonth(), ruleFindings
        );

        try {
            String rawResponse = openRouterClient.getCompletion(systemPrompt, userPrompt);
            AIInsight insight = parseAIResponse(rawResponse, devId);
            return aiInsightRepository.save(insight);
        } catch (Exception e) {
            log.error("AI service failure, utilizing local analysis engine. Error: {}", e.getMessage());
            AIInsight fallback = generateLocalFallback(metrics, ruleFindings);
            return aiInsightRepository.save(fallback);
        }
    }

    private AIInsight parseAIResponse(String rawResponse, Long developerId) {
        try {
            // Strip markdown block markers if returned by model
            String cleanJson = rawResponse.trim();
            if (cleanJson.startsWith("```")) {
                cleanJson = cleanJson.replaceAll("^```json\\s*", "");
                cleanJson = cleanJson.replaceAll("^```\\s*", "");
                cleanJson = cleanJson.replaceAll("\\s*```$", "");
            }
            cleanJson = cleanJson.trim();

            JsonNode root = objectMapper.readTree(cleanJson);
            
            String summary = root.path("summary").asText("");
            String priority = root.path("priority").asText("MEDIUM").toUpperCase();
            if (!List.of("LOW", "MEDIUM", "HIGH").contains(priority)) {
                priority = "MEDIUM";
            }

            List<String> rootCauses = new ArrayList<>();
            root.path("rootCauses").forEach(node -> rootCauses.add(node.asText()));

            List<String> risks = new ArrayList<>();
            root.path("risks").forEach(node -> risks.add(node.asText()));

            List<String> recommendations = new ArrayList<>();
            root.path("recommendations").forEach(node -> recommendations.add(node.asText()));

            return AIInsight.builder()
                    .developerId(developerId)
                    .summary(summary)
                    .priority(priority)
                    .rootCauses(rootCauses)
                    .risks(risks)
                    .recommendations(recommendations)
                    .createdAt(LocalDateTime.now())
                    .build();

        } catch (Exception e) {
            log.error("Failed to parse JSON response from OpenRouter: {}. Raw was: {}", e.getMessage(), rawResponse);
            throw new RuntimeException("AI response parse failure", e);
        }
    }

    public AIInsight generateLocalFallback(DeveloperMetricsDTO metrics, String ruleFindings) {
        // Fallback generator based on rules/heuristics
        String summary;
        String priority = "LOW";
        List<String> rootCauses = new ArrayList<>();
        List<String> risks = new ArrayList<>();
        List<String> recommendations = new ArrayList<>();

        int issueCount = metrics.getCompletedIssuesCount();
        double leadTime = metrics.getLeadTimeDays();
        double cycleTime = metrics.getCycleTimeDays();
        double bugRate = metrics.getBugRatePercent();
        double deployFreq = metrics.getDeploymentFrequencyPerMonth();
        double prThroughput = metrics.getPrThroughputPerMonth();

        // Evaluate issues to build a customized report
        if (bugRate > 15.0) {
            priority = "HIGH";
            summary = String.format("Developer %s exhibits stable delivery throughput, but quality metrics indicate an elevated escape rate with a bug rate of %.1f%%. Quality assurance and unit testing coverage require immediate remediation.", metrics.getDeveloperName(), bugRate);
            rootCauses.add("Rapid code merges bypass locally executed integration tests");
            rootCauses.add("Reviews focus on code style rather than behavioral edge cases");
            risks.add("Higher QA overhead and frequent patches disrupt planned sprint items");
            risks.add("Potential erosion of production stability and end-user trust");
            recommendations.add("Enforce standard peer reviews focusing on functional path coverage");
            recommendations.add("Increase unit test coverage to 80%+ on modified components");
        } else if (cycleTime > 14.0 || leadTime > 10.0) {
            priority = "HIGH";
            summary = String.format("Delivery velocity is constrained for %s, highlighted by a cycle time of %.1f days. Large task scope and blockages in PR reviews are likely key factors.", metrics.getDeveloperName(), cycleTime);
            rootCauses.add("Issues contain too many nested requirements, delaying completion");
            rootCauses.add("Merged PRs wait in staging environments due to manual verification processes");
            risks.add("Risk of missed deliverables and delayed feature releases");
            risks.add("Accumulation of large code changes leading to merge conflicts");
            recommendations.add("Deconstruct user stories into small sub-tasks (< 3 days effort)");
            recommendations.add("Establish team alerts to speed up peer reviews of open pull requests");
        } else if (deployFreq < 4.0 || prThroughput < 8.0) {
            priority = "MEDIUM";
            summary = String.format("Delivery cadence for %s is slower than typical benchmarks (%.1f deployments/month). Code changes are bundled in large increments.", metrics.getDeveloperName(), deployFreq);
            rootCauses.add("Infrequent production deployments due to heavy reliance on manual CI releases");
            rootCauses.add("Developer operates on long-lived feature branches rather than trunk-based development");
            risks.add("Higher risk of deployment failures when batch size is large");
            risks.add("Lack of real-time production feedback loop");
            recommendations.add("Adopt continuous integration by committing code to the main branch daily");
            recommendations.add("Automate test suites in the deployment pipeline");
        } else {
            summary = String.format("Overall delivery health for %s is highly optimal. Metrics reflect excellent alignment between velocity, throughput, and code quality.", metrics.getDeveloperName());
            rootCauses.add("Excellent adherence to agile best practices and task definition");
            rootCauses.add("Highly integrated and automated CI/CD pipeline runs");
            risks.add("Burnout risk if high performance levels are maintained without scheduled breathing room");
            recommendations.add("Share successful testing and PR review patterns with other team members");
            recommendations.add("Automate repetitive tasks to preserve focus on complex architectural issues");
        }

        return AIInsight.builder()
                .developerId(metrics.getDeveloperId())
                .summary(summary)
                .priority(priority)
                .rootCauses(rootCauses)
                .risks(risks)
                .recommendations(recommendations)
                .createdAt(LocalDateTime.now())
                .build();
    }
}
