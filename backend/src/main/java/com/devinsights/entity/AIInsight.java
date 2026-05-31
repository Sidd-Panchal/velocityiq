package com.devinsights.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ai_insights")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIInsight {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "developer_id", nullable = false)
    private Long developerId;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String summary;

    @Column(nullable = false)
    private String priority; // LOW, MEDIUM, HIGH

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "ai_insight_root_causes", joinColumns = @JoinColumn(name = "ai_insight_id"))
    @Column(name = "root_cause", columnDefinition = "TEXT")
    @Builder.Default
    private List<String> rootCauses = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "ai_insight_risks", joinColumns = @JoinColumn(name = "ai_insight_id"))
    @Column(name = "risk", columnDefinition = "TEXT")
    @Builder.Default
    private List<String> risks = new ArrayList<>();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "ai_insight_recommendations", joinColumns = @JoinColumn(name = "ai_insight_id"))
    @Column(name = "recommendation", columnDefinition = "TEXT")
    @Builder.Default
    private List<String> recommendations = new ArrayList<>();

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
