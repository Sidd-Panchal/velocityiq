package com.devinsights.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TeamSummaryDTO {
    private String teamName;
    private double teamHealthScore;
    private double averageLeadTimeDays;
    private double averageCycleTimeDays;
    private double averageBugRatePercent;
    
    private int totalCompletedIssues;
    private int totalMergedPRs;
    private int totalProductionBugs;
    
    private List<DeveloperHealthSummaryDTO> developers;
    private List<TeamTrendPointDTO> healthTrends;
    private List<String> bottlenecks;
    private String aiTeamSummary;
}
