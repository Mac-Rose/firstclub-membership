package com.firstclub.membership.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Async executor for event-driven tier evaluation and observer notifications.
 * Decouples the order-processing path from tier re-evaluation.
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    @Value("${firstclub.async.core-pool-size:4}")
    private int corePoolSize;

    @Value("${firstclub.async.max-pool-size:8}")
    private int maxPoolSize;

    @Value("${firstclub.async.queue-capacity:100}")
    private int queueCapacity;

    @Bean(name = "tierEvaluationExecutor")
    public Executor tierEvaluationExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix("tier-eval-");
        executor.initialize();
        return executor;
    }
}
