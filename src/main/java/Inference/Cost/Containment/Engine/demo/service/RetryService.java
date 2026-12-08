package Inference.Cost.Containment.Engine.demo.service;

import Inference.Cost.Containment.Engine.demo.exception.GroqApiException;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class RetryService {

    private static final Logger logger =
            LoggerFactory.getLogger(RetryService.class);

    @Value("${groq.retry.max-attempts:3}")
    private int maxAttempts;

    @Value("${groq.retry.initial-delay:1000}")
    private long initialDelay;

    @Value("${groq.retry.max-delay:10000}")
    private long maxDelay;

    public <T> T execute(Supplier<T> operation) {

        int attempt = 1;

        while (true) {

            try {

                return operation.get();

            } catch (GroqApiException exception) {

                if (exception.getStatusCode() != 429
                        || attempt >= maxAttempts) {

                    throw exception;
                }

                long delay = calculateDelay(
                        attempt,
                        exception.getRetryAfter()
                );

                if (delay > maxDelay) {
                    throw exception;
                }

                logger.warn(
                        "Rate limited. Retry attempt {} after {} ms",
                        attempt + 1,
                        delay
                );

                try {

                    Thread.sleep(delay);

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    throw new IllegalStateException(
                            "Retry interrupted", e
                    );
                }

                attempt++;
            }
        }
    }

    private long calculateDelay(int attempt,
                                String retryAfter) {

        long exponentialDelay = Math.min(
                maxDelay,
                initialDelay * (1L << Math.min(attempt - 1, 20))
        );

        long jitter = ThreadLocalRandom.current()
                .nextLong(0, 251);

        long delay = exponentialDelay + jitter;

        if (retryAfter != null) {

            try {

                long seconds = Long.parseLong(
                        retryAfter.trim()
                );

                if (seconds >= 0) {

                    long providerDelay =
                            Math.multiplyExact(seconds, 1000);

                    delay = Math.max(delay, providerDelay);
                }

            } catch (NumberFormatException |
                     ArithmeticException e) {

                // Do not retry if the provider delay
                // cannot be interpreted safely.
                return Long.MAX_VALUE;
            }
        }

        return delay;
    }
}