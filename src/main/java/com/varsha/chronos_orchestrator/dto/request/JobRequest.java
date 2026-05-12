package com.varsha.chronos_orchestrator.dto.request;

import com.varsha.chronos_orchestrator.enums.JobType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class JobRequest {

    @NotBlank
    private String name;

    @NotNull
    private JobType jobType;

    @NotBlank
    private String payload;

    @NotNull
    @Future
    private LocalDateTime scheduleTime;

    private Integer maxRetries = 3;

    private String recurrencePattern;
}
