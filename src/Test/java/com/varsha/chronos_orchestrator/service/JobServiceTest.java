package com.varsha.chronos_orchestrator.service;

import com.varsha.chronos_orchestrator.dto.request.JobRequest;
import com.varsha.chronos_orchestrator.dto.response.JobResponse;
import com.varsha.chronos_orchestrator.entity.Job;
import com.varsha.chronos_orchestrator.enums.JobStatus;
import com.varsha.chronos_orchestrator.enums.JobType;
import com.varsha.chronos_orchestrator.queue.JobProducer;
import com.varsha.chronos_orchestrator.repository.JobRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepository jobRepository;

    @Mock
    private JobProducer jobProducer;

    @InjectMocks
    private JobService jobService;

    @Test
    void createJob_ShouldCreateJobSuccessfully() {

        JobRequest request = new JobRequest();
        request.setName("Demo Job");
        request.setJobType(JobType.EMAIL);
        request.setPayload("SUCCESS");
        request.setScheduleTime(LocalDateTime.now());
        request.setMaxRetries(3);

        Job savedJob = Job.builder()
                .id(1L)
                .name("Demo Job")
                .status(JobStatus.SCHEDULED)
                .build();

        when(jobRepository.save(any(Job.class)))
                .thenReturn(savedJob);

        JobResponse response =
                jobService.createJob(request);

        assertNotNull(response);
        assertEquals("Demo Job",
                response.getName());

        verify(jobProducer, times(1))
                .sendJob(savedJob);
    }

    @Test
    void getJob_ShouldReturnJob() {

        Job job = Job.builder()
                .id(1L)
                .name("Test Job")
                .status(JobStatus.SUCCESS)
                .build();

        when(jobRepository.findById(1L))
                .thenReturn(Optional.of(job));

        JobResponse response =
                jobService.getJob(1L);

        assertEquals("Test Job",
                response.getName());

        assertEquals(JobStatus.SUCCESS,
                response.getStatus());
    }

    @Test
    void getAllJobs_ShouldReturnJobList() {

        Job job = Job.builder()
                .id(1L)
                .name("Job1")
                .status(JobStatus.SCHEDULED)
                .build();

        when(jobRepository.findAll())
                .thenReturn(List.of(job));

        List<JobResponse> jobs =
                jobService.getAllJobs();

        assertFalse(jobs.isEmpty());

        assertEquals(1, jobs.size());
    }

    @Test
    void cancelJob_ShouldUpdateStatus() {

        Job job = Job.builder()
                .id(1L)
                .status(JobStatus.SCHEDULED)
                .build();

        when(jobRepository.findById(1L))
                .thenReturn(Optional.of(job));

        jobService.cancelJob(1L);

        assertEquals(JobStatus.CANCELLED,
                job.getStatus());

        verify(jobRepository, times(1))
                .save(job);
    }

    @Test
    void rescheduleJob_ShouldUpdateScheduleTime() {

        Job job = Job.builder()
                .id(1L)
                .status(JobStatus.SCHEDULED)
                .build();

        when(jobRepository.findById(1L))
                .thenReturn(Optional.of(job));

        when(jobRepository.save(any(Job.class)))
                .thenReturn(job);

        JobResponse response =
                jobService.rescheduleJob(
                        1L,
                        "2026-05-12T23:00:00"
                );

        assertNotNull(response);

        verify(jobRepository, times(1))
                .save(job);
    }

    @Test
    void getStats_ShouldReturnStats() {

        when(jobRepository.countByStatus(JobStatus.SCHEDULED))
                .thenReturn(2L);

        when(jobRepository.countByStatus(JobStatus.RUNNING))
                .thenReturn(1L);

        when(jobRepository.countByStatus(JobStatus.SUCCESS))
                .thenReturn(5L);

        when(jobRepository.countByStatus(JobStatus.FAILED))
                .thenReturn(1L);

        Map<String, Long> stats =
                jobService.getStats();

        assertEquals(2L,
                stats.get("SCHEDULED"));

        assertEquals(5L,
                stats.get("SUCCESS"));
    }
}