package com.devinsights.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "production_bugs")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductionBug {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "issue_id")
    private Long issueId;

    @Column(name = "developer_id", nullable = false)
    private Long developerId;

    @Column(nullable = false)
    private String title;

    @Column(name = "reported_date", nullable = false)
    private LocalDateTime reportedDate;
}
