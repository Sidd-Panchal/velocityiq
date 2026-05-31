package com.devinsights.dto;

import com.devinsights.entity.AIInsight;
import com.devinsights.entity.Recommendation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeveloperDashboardDTO {
    private Long developerId;
    private String developerName;
    private String developerTeam;
    private String developerRole;
    private DeveloperMetricsDTO metrics;
    private List<Recommendation> recommendations;
    private AIInsight aiInsight;
    private List<MonthlyTrendDTO> trends;
    private List<TimelineItemDTO> rootCauseTimeline;
}
