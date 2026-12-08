package Inference.Cost.Containment.Engine.demo.service;

import Inference.Cost.Containment.Engine.demo.exception.DuplicateRequestException;

import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Service
public class IdempotencyService {

    private enum RequestStatus {
        PROCESSING,
        COMPLETED,
        FAILED_OR_UNKNOWN
    }

    private final ConcurrentHashMap<String, RequestStatus>
            requests = new ConcurrentHashMap<>();

    public <T> T execute(String idempotencyKey,
                         Supplier<T> operation) {

        if (idempotencyKey == null
                || idempotencyKey.isBlank()
                || idempotencyKey.length() > 128) {

            throw new IllegalArgumentException(
                    "A valid Idempotency-Key is required"
            );
        }

        RequestStatus existing = requests.putIfAbsent(
                idempotencyKey,
                RequestStatus.PROCESSING
        );

        if (existing != null) {

            throw new DuplicateRequestException(
                    "Request with this idempotency key already exists"
            );
        }

        try {

            T response = operation.get();

            requests.put(
                    idempotencyKey,
                    RequestStatus.COMPLETED
            );

            return response;

        } catch (RuntimeException exception) {

            requests.put(
                    idempotencyKey,
                    RequestStatus.FAILED_OR_UNKNOWN
            );

            throw exception;
        }
    }
}