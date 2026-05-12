package com.varsha.chronos_orchestrator.service;

import com.varsha.chronos_orchestrator.dto.request.JobRequest;
import com.varsha.chronos_orchestrator.dto.response.JobResponse;
import com.varsha.chronos_orchestrator.entity.Job;
import com.varsha.chronos_orchestrator.enums.JobStatus;
import com.varsha.chronos_orchestrator.queue.JobProducer;
import com.varsha.chronos_orchestrator.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;
    private final JobProducer jobProducer;

    public JobResponse createJob(JobRequest request) {

        Job job = Job.builder()
                .name(request.getName())
                .jobType(request.getJobType())
                .payload(request.getPayload())
                .scheduleTime(request.getScheduleTime())
                .nextRunTime(request.getScheduleTime())
                .status(JobStatus.SCHEDULED)
                .retryCount(0)
                .maxRetries(request.getMaxRetries())
                .recurrencePattern(request.getRecurrencePattern())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        Job savedJob = jobRepository.save(job);

        jobProducer.sendJob(savedJob);

        return mapToResponse(savedJob);
    }
    public JobResponse getJob(Long id) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Job not found"));

        return mapToResponse(job);
    }
    public List<JobResponse> getAllJobs() {

        return jobRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
    private JobResponse mapToResponse(Job job) {

        return JobResponse.builder()
                .id(job.getId())
                .name(job.getName())
                .jobType(job.getJobType())
                .payload(job.getPayload())
                .scheduleTime(job.getScheduleTime())
                .status(job.getStatus())
                .retryCount(job.getRetryCount())
                .maxRetries(job.getMaxRetries())
                .recurrencePattern(job.getRecurrencePattern())
                .createdAt(job.getCreatedAt())
                .updatedAt(job.getUpdatedAt())
                .build();
    }

    public void cancelJob(Long id) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Job not found"));

        job.setStatus(JobStatus.CANCELLED);

        job.setUpdatedAt(LocalDateTime.now());

        jobRepository.save(job);
    }
    public JobResponse rescheduleJob(
            Long id,
            String newTime
    ) {

        Job job = jobRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Job not found"));

        LocalDateTime updatedTime =
                LocalDateTime.parse(newTime);

        job.setScheduleTime(updatedTime);

        job.setNextRunTime(updatedTime);

        job.setStatus(JobStatus.SCHEDULED);

        job.setUpdatedAt(LocalDateTime.now());

        Job updatedJob = jobRepository.save(job);

        return mapToResponse(updatedJob);
    }

    public Map<String, Long> getStats() {

        Map<String, Long> stats = new HashMap<>();

        stats.put(
                "SCHEDULED",
                jobRepository.countByStatus(JobStatus.SCHEDULED)
        );

        stats.put(
                "RUNNING",
                jobRepository.countByStatus(JobStatus.RUNNING)
        );

        stats.put(
                "SUCCESS",
                jobRepository.countByStatus(JobStatus.SUCCESS)
        );

        stats.put(
                "FAILED",
                jobRepository.countByStatus(JobStatus.FAILED)
        );

        return stats;
    }
}