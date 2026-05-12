package com.varsha.chronos_orchestrator.controller;

import com.varsha.chronos_orchestrator.dto.request.JobRequest;
import com.varsha.chronos_orchestrator.dto.response.JobResponse;
import com.varsha.chronos_orchestrator.service.JobService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @PostMapping
    public ResponseEntity<JobResponse> createJob(
            @Valid @RequestBody JobRequest request
    ) {

        return ResponseEntity.ok(
                jobService.createJob(request)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<JobResponse> getJob(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                jobService.getJob(id)
        );
    }
    @GetMapping
    public ResponseEntity<List<JobResponse>> getAllJobs() {

        return ResponseEntity.ok(
                jobService.getAllJobs()
        );
    }
    @PutMapping("/{id}/cancel")
    public ResponseEntity<String> cancelJob(
            @PathVariable Long id
    ) {

        jobService.cancelJob(id);

        return ResponseEntity.ok("Job cancelled");
    }

    @PutMapping("/{id}/reschedule")
    public ResponseEntity<JobResponse> rescheduleJob(
            @PathVariable Long id,
            @RequestParam String newTime
    ) {

        return ResponseEntity.ok(
                jobService.rescheduleJob(id, newTime)
        );
    }
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats() {

        return ResponseEntity.ok(
                jobService.getStats()
        );
    }
}
