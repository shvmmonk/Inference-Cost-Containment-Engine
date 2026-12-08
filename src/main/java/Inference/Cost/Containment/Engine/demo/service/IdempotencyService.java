package Inference.Cost.Containment.Engine.demo.service;

import org.springframework.stereotype.Service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.function.Function;

@Service
public class IdempotencyService {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    IdempotencyService.class
            );

    private final UsageTrackingService usageTrackingService;

    public IdempotencyService(
            UsageTrackingService usageTrackingService) {

        this.usageTrackingService = usageTrackingService;
    }

    public <T> T execute(

            String idempotencyKey,

            String model,

            Integer maxCompletionTokens,

            Function<Long, T> operation) {

        if (idempotencyKey == null

                || idempotencyKey.isBlank()

                || idempotencyKey.length() > 128) {

            throw new IllegalArgumentException(
                    "A valid Idempotency-Key is required"
            );
        }

        String keyHash = hashKey(idempotencyKey);

        Long recordId = usageTrackingService.startRequest(

                keyHash,

                model,

                maxCompletionTokens
        );

        try {

            return operation.apply(recordId);

        } catch (RuntimeException exception) {

            try {

                usageTrackingService
                        .markFailedOrUnknown(recordId);

            } catch (RuntimeException persistenceError) {

                exception.addSuppressed(persistenceError);

                logger.error(
                        "Unable to update failed inference record: {}",
                        recordId
                );
            }

            throw exception;
        }
    }

    private String hashKey(String key) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    key.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "Unable to hash idempotency key", e
            );
        }
    }
}