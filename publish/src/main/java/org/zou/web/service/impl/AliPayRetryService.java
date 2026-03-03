package org.zou.web.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

/**
 * Alipay Retry Service
 * Provides retry mechanisms for Alipay operations with exponential backoff
 */
@Slf4j
@Service
public class AliPayRetryService {

    private static final int MAX_RETRIES = 3;
    private static final long INITIAL_DELAY_MS = 1000; // 1 second
    private static final long MAX_DELAY_MS = 10000; // 10 seconds

    /**
     * Execute operation with exponential backoff retry
     */
    public <T> T executeWithRetry(RetryableOperation<T> operation, String operationName) {
        Exception lastException = null;

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                log.debug("Executing {} attempt {}/{}", operationName, attempt, MAX_RETRIES);
                T result = operation.execute();
                if (attempt > 1) {
                    log.info("{} succeeded on attempt {}", operationName, attempt);
                }
                return result;
            } catch (Exception e) {
                lastException = e;
                log.warn("{} failed on attempt {}: {}", operationName, attempt, e.getMessage());

                if (attempt < MAX_RETRIES) {
                    long delayMs = calculateExponentialDelay(attempt);
                    log.debug("Retrying {} in {}ms", operationName, delayMs);
                    try {
                        Thread.sleep(delayMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("Retry interrupted", ie);
                    }
                }
            }
        }

        log.error("{} failed after {} attempts", operationName, MAX_RETRIES);
        throw new RuntimeException(operationName + " failed after " + MAX_RETRIES + " attempts", lastException);
    }

    /**
     * Execute operation with retry asynchronously
     */
    public <T> CompletableFuture<T> executeWithRetryAsync(RetryableOperation<T> operation, String operationName) {
        return CompletableFuture.supplyAsync(() -> executeWithRetry(operation, operationName));
    }

    /**
     * Calculate exponential backoff delay
     */
    private long calculateExponentialDelay(int attempt) {
        long delay = INITIAL_DELAY_MS * (long) Math.pow(2, attempt - 1);
        return Math.min(delay, MAX_DELAY_MS);
    }

    /**
     * Functional interface for retryable operations
     */
    @FunctionalInterface
    public interface RetryableOperation<T> {
        T execute() throws Exception;
    }
}