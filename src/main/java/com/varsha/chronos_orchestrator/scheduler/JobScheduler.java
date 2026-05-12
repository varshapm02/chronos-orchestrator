package com.varsha.chronos_orchestrator.scheduler;

import com.varsha.chronos_orchestrator.entity.Job;
import com.varsha.chronos_orchestrator.enums.JobStatus;
import com.varsha.chronos_orchestrator.queue.JobProducer;
import com.varsha.chronos_orchestrator.repository.JobRepository;
import com.varsha.chronos_orchestrator.worker.JobConsumer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobScheduler {

    private final JobRepository jobRepository;
    private final JobConsumer jobConsumer;

    private final JobProducer jobProducer;

    @Scheduled(fixedRate = 10000)
    public void scheduleJobs() {

        log.info("Checking for scheduled jobs...");

        List<Job> jobs = jobRepository
                .findByStatusInAndNextRunTimeBefore(
                        List.of(
                                JobStatus.SCHEDULED,
                                JobStatus.RETRYING
                        ),
                        LocalDateTime.now()
                );
        log.info("Found jobs count: {}", jobs.size());

        for (Job job : jobs) {

            job.setStatus(JobStatus.QUEUED);

            jobRepository.save(job);

            jobProducer.sendJob(job);

            log.info("Queued job: {}", job.getId());
        }
    }
}
