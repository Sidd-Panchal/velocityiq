package com.devinsights.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeveloperMetricsDTO {
    private Long developerId;
    private String developerName;
    private double leadTimeDays;
    private double cycleTimeDays;
    private double bugRatePercent;
    private double deploymentFrequencyPerMonth;
    private double prThroughputPerMonth;
    private double healthScore;
    
    // Counts
    private int completedIssuesCount;
    private int mergedPRsCount;
    private int productionBugsCount;
}
