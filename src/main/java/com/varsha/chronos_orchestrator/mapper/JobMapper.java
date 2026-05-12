package com.varsha.chronos_orchestrator.mapper;

import com.varsha.chronos_orchestrator.dto.request.JobRequest;
import com.varsha.chronos_orchestrator.dto.response.JobResponse;
import com.varsha.chronos_orchestrator.entity.Job;

public class JobMapper {

    public static Job toEntity(JobRequest dto) {

        Job job = new Job();
        job.setName(dto.getName());
        job.setPayload(dto.getPayload());
        job.setScheduleTime(dto.getScheduleTime());
        job.setJobType(dto.getJobType());

        return job;
    }
    public static JobResponse toDto(Job job) {

        JobResponse dto = new JobResponse();
        dto.setId(job.getId());
        dto.setName(job.getName());
        dto.setStatus(job.getStatus());
        dto.setPayload(job.getPayload());
        dto.setScheduleTime(job.getScheduleTime());

        return dto;
    }
}