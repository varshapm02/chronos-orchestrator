package com.varsha.chronos_orchestrator.entity;

import com.varsha.chronos_orchestrator.enums.JobStatus;
import com.varsha.chronos_orchestrator.enums.JobType;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "jobs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private JobType jobType;

    @Column(columnDefinition = "TEXT")
    private String payload;

    private LocalDateTime scheduleTime;

    @Column(name = "next_run_time")
    private LocalDateTime nextRunTime;

    @Enumerated(EnumType.STRING)
    private JobStatus status;

    private Integer retryCount;

    private Integer maxRetries;

    private String recurrencePattern;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}