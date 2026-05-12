package com.varsha.chronos_orchestrator.repository;

import com.varsha.chronos_orchestrator.entity.Job;
import com.varsha.chronos_orchestrator.enums.JobStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByNextRunTimeBeforeAndStatusIn(
            LocalDateTime time,
            List<JobStatus> statuses
    );
    List<Job> findByStatusInAndNextRunTimeBefore(
            List<JobStatus> statuses,
            LocalDateTime time
    );
    Long countByStatus(JobStatus status);
}