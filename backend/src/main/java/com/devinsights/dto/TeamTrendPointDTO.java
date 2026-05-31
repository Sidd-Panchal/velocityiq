package com.devinsights.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamTrendPointDTO {
    private String month;
    private double averageHealthScore;
    private int deploymentCount;
    private int bugCount;
    private int completedIssuesCount;
    private int mergedPRsCount;
}
