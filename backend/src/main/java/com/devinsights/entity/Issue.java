package com.devinsights.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "issues")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Issue {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "developer_id")
    private Long developerId;

    @Column(nullable = false)
    private String status; // e.g. "TODO", "IN_PROGRESS", "COMPLETED"

    @Column(name = "created_date", nullable = false)
    private LocalDateTime createdDate;

    @Column(name = "in_progress_date")
    private LocalDateTime inProgressDate;

    @Column(name = "completed_date")
    private LocalDateTime completedDate;
}
