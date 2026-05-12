package com.varsha.chronos_orchestrator.queue;

import com.varsha.chronos_orchestrator.entity.Job;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class JobProducer {

    private final RabbitTemplate rabbitTemplate;

    public void sendJob(Job job) {

        log.info("Sending job to queue: {}", job.getId());

        rabbitTemplate.convertAndSend(
                QueueConstants.JOB_EXCHANGE,
                QueueConstants.JOB_ROUTING_KEY,
                job.getId()
        );
    }
}
