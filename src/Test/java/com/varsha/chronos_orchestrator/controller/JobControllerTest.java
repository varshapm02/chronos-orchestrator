package com.varsha.chronos_orchestrator.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.varsha.chronos_orchestrator.dto.request.JobRequest;
import com.varsha.chronos_orchestrator.dto.response.JobResponse;
import com.varsha.chronos_orchestrator.enums.JobStatus;
import com.varsha.chronos_orchestrator.enums.JobType;
import com.varsha.chronos_orchestrator.service.JobService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(JobController.class)
class JobControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private JobService jobService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void createJob_ShouldReturnJobResponse() throws Exception {

        JobRequest request = new JobRequest();
        request.setName("Test Job");
        request.setJobType(JobType.EMAIL);
        request.setPayload("SUCCESS");
        request.setScheduleTime(LocalDateTime.now());
        request.setMaxRetries(3);

        JobResponse response = JobResponse.builder()
                .id(1L)
                .name("Test Job")
                .status(JobStatus.SCHEDULED)
                .build();

        when(jobService.createJob(request))
                .thenReturn(response);

        mockMvc.perform(post("/api/jobs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Test Job"));
    }

    @Test
    void getJob_ShouldReturnJob() throws Exception {

        JobResponse response = JobResponse.builder()
                .id(1L)
                .name("Demo Job")
                .status(JobStatus.SUCCESS)
                .build();

        when(jobService.getJob(1L))
                .thenReturn(response);

        mockMvc.perform(get("/api/jobs/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Demo Job"));
    }

    @Test
    void getAllJobs_ShouldReturnJobList() throws Exception {

        JobResponse response = JobResponse.builder()
                .id(1L)
                .name("Job1")
                .status(JobStatus.SCHEDULED)
                .build();

        when(jobService.getAllJobs())
                .thenReturn(List.of(response));

        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Job1"));
    }

    @Test
    void cancelJob_ShouldReturnSuccessMessage() throws Exception {

        doNothing().when(jobService).cancelJob(1L);

        mockMvc.perform(put("/api/jobs/1/cancel"))
                .andExpect(status().isOk())
                .andExpect(content().string("Job cancelled"));
    }

    @Test
    void rescheduleJob_ShouldReturnUpdatedJob() throws Exception {

        JobResponse response = JobResponse.builder()
                .id(1L)
                .name("Rescheduled Job")
                .status(JobStatus.SCHEDULED)
                .build();

        when(jobService.rescheduleJob(1L,
                "2026-05-12T23:00:00"))
                .thenReturn(response);

        mockMvc.perform(
                        put("/api/jobs/1/reschedule")
                                .param("newTime",
                                        "2026-05-12T23:00:00")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name")
                        .value("Rescheduled Job"));
    }

    @Test
    void getStats_ShouldReturnStats() throws Exception {

        Map<String, Long> stats = Map.of(
                "SUCCESS", 2L,
                "FAILED", 1L
        );

        when(jobService.getStats())
                .thenReturn(stats);

        mockMvc.perform(get("/api/jobs/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.SUCCESS").value(2))
                .andExpect(jsonPath("$.FAILED").value(1));
    }
}