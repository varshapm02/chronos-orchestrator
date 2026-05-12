package com.varsha.chronos_orchestrator.config;

import com.varsha.chronos_orchestrator.queue.QueueConstants;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Bean
    public Queue jobQueue() {
        return new Queue(QueueConstants.JOB_QUEUE);
    }

    @Bean
    public DirectExchange exchange() {
        return new DirectExchange(
                QueueConstants.JOB_EXCHANGE
        );
    }

    @Bean
    public Binding binding(
            Queue jobQueue,
            DirectExchange exchange
    ) {

        return BindingBuilder
                .bind(jobQueue)
                .to(exchange)
                .with(QueueConstants.JOB_ROUTING_KEY);
    }
}