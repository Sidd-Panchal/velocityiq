package com.devinsights.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonthlyTrendDTO {
    private String month; // e.g. "Jan", "Feb", "Mar"
    private double leadTimeDays;
    private double cycleTimeDays;
    private double bugRatePercent;
    private int completedIssuesCount;
    private int mergedPRsCount;
    private int productionBugsCount;
    private double healthScore;
}
