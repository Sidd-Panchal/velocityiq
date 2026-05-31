package com.devinsights.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeveloperHealthSummaryDTO {
    private Long developerId;
    private String name;
    private String role;
    private double healthScore;
    private double leadTimeDays;
    private double cycleTimeDays;
    private double bugRatePercent;
    private int completedIssuesCount;
    private int mergedPRsCount;
}
