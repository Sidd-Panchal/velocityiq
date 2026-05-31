package com.devinsights.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "deployments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Deployment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "deployment_date", nullable = false)
    private LocalDateTime deploymentDate;

    @Column(nullable = false)
    private String status; // e.g. "SUCCESS", "FAILURE"
}
