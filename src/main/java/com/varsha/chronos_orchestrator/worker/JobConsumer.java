package com.varsha.chronos_orchestrator.worker;

import com.varsha.chronos_orchestrator.entity.Job;
import com.varsha.chronos_orchestrator.enums.JobStatus;
import com.varsha.chronos_orchestrator.queue.QueueConstants;
import com.varsha.chronos_orchestrator.repository.JobRepository;
import com.varsha.chronos_orchestrator.util.RecurrenceUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobConsumer {

    private final JobRepository jobRepository;

    @RabbitListener(queues = QueueConstants.JOB_QUEUE)
    public void consumeJob(Long jobId) {

        log.info("Received job: {}", jobId);

        Job job = jobRepository.findById(jobId)
                .orElseThrow(() ->
                        new RuntimeException("Job not found"));

        try {
            job.setStatus(JobStatus.RUNNING);
            jobRepository.save(job);
            executeJob(job);
            job.setStatus(JobStatus.SUCCESS);

            if (job.getRecurrencePattern() != null) {

                job.setNextRunTime(
                        RecurrenceUtil.calculateNextRun(
                                job.getRecurrencePattern(),
                                LocalDateTime.now()
                        )
                );
                job.setStatus(JobStatus.SCHEDULED);
            }

            jobRepository.save(job);
            log.info("Job completed: {}", jobId);

        } catch (Exception ex) {
            log.error("Job failed: {}", jobId);
            handleRetry(job);
        }
    }
    private void handleRetry(Job job) {

        int retries = job.getRetryCount() + 1;

        job.setRetryCount(retries);

        if (retries <= job.getMaxRetries()) {

            job.setStatus(JobStatus.RETRYING);
            job.setNextRunTime( LocalDateTime.now() .plusMinutes(retries));
            log.info("Retry scheduled for job {}",job.getId() );

        }
           else {

                job.setStatus(JobStatus.FAILED);

                log.error( "Max retries exceeded for job {}",job.getId());

                log.error("NOTIFY USER: Job {} permanently failed after {} retries", job.getId(), retries);
            }
        jobRepository.save(job);
    }

    private void executeJob(Job job)
            throws InterruptedException {

        log.info("Executing job: {}", job.getName());

        if (job.getPayload().contains("FAIL")) {
            throw new RuntimeException("Forced failure");
        }

        Thread.sleep(5000);

        log.info("Execution completed");
    }
}