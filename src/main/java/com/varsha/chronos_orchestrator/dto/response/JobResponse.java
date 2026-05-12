package com.varsha.chronos_orchestrator.dto.response;

import com.varsha.chronos_orchestrator.enums.JobStatus;
import com.varsha.chronos_orchestrator.enums.JobType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class JobResponse {

    private Long id;

    private String name;

    private JobType jobType;

    private String payload;

    private LocalDateTime scheduleTime;

    private JobStatus status;

    private Integer retryCount;

    private String recurrencePattern;

    private Integer maxRetries;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}