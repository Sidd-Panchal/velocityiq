package com.devinsights.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TimelineItemDTO {
    private String eventType; // BUG, PR_MERGE, SLOW_ISSUE, DEPLOYMENT_FAILURE
    private String title;
    private String description;
    private LocalDateTime timestamp;
    private String impact; // HIGH, MEDIUM, LOW
}
