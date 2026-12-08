package Inference.Cost.Containment.Engine.demo.exception;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.MethodArgumentNotValidException;

import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpHeaders;
import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.web.client.ResourceAccessException;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.Map;
import java.util.LinkedHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger =
            LoggerFactory.getLogger(
                    GlobalExceptionHandler.class
            );

    // 1. Input validation errors

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>>
            handleValidationException(
                    MethodArgumentNotValidException exception) {

        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error -> errors.put(
                        error.getField(),
                        error.getDefaultMessage()
                ));

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("status", 400);
        response.put("error", "Validation Failed");
        response.put("errors", errors);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    // 2. Provider HTTP errors

    @ExceptionHandler(GroqApiException.class)
    public ResponseEntity<Map<String, Object>>
            handleGroqException(GroqApiException exception) {

        int providerStatus = exception.getStatusCode();

        HttpStatus status;
        String message;

        switch (providerStatus) {

            case 429:
                status = HttpStatus.SERVICE_UNAVAILABLE;
                message = "Inference provider rate limit reached";
                break;

            case 401:
            case 403:
                status = HttpStatus.BAD_GATEWAY;
                message = "Inference provider authentication failed";
                break;

            case 503:
                status = HttpStatus.SERVICE_UNAVAILABLE;
                message = "Inference provider temporarily unavailable";
                break;

            default:
                status = HttpStatus.BAD_GATEWAY;
                message = "Inference provider request failed";
        }

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("status", status.value());
        response.put("error", message);

        HttpHeaders headers = new HttpHeaders();

        if (providerStatus == 429
                && exception.getRetryAfter() != null
                && exception.getRetryAfter().matches("[0-9]+")) {

            headers.set(
                    HttpHeaders.RETRY_AFTER,
                    exception.getRetryAfter()
            );
        }

        return ResponseEntity
                .status(status)
                .headers(headers)
                .body(response);
    }

    // 3. Network failures and timeouts

    @ExceptionHandler(ResourceAccessException.class)
    public ResponseEntity<Map<String, Object>>
            handleNetworkException(
                    ResourceAccessException exception) {

        Throwable cause = exception.getMostSpecificCause();

        boolean timeout =
                cause instanceof SocketTimeoutException
                || cause instanceof HttpTimeoutException;

        HttpStatus status = timeout
                ? HttpStatus.GATEWAY_TIMEOUT
                : HttpStatus.BAD_GATEWAY;

        return buildResponse(
                status,
                timeout
                        ? "Inference provider timed out"
                        : "Unable to communicate with inference provider"
        );
    }

    // 4. Duplicate requests

    @ExceptionHandler(DuplicateRequestException.class)
    public ResponseEntity<Map<String, Object>>
            handleDuplicateRequest(
                    DuplicateRequestException exception) {

        return buildResponse(
                HttpStatus.CONFLICT,
                exception.getMessage()
        );
    }

    // 5. Invalid request body

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>>
            handleMalformedJson(
                    HttpMessageNotReadableException exception) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid JSON request body"
        );
    }

    // 6. Invalid arguments

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>>
            handleInvalidArgument(
                    IllegalArgumentException exception) {

        return buildResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid request arguments"
        );
    }

    // 7. Internal processing failures

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>>
            handleInternalError(
                    IllegalStateException exception) {

        logger.error(
                "Internal processing failure: {}",
                exception.getClass().getSimpleName()
        );

        return buildResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Internal processing error"
        );
    }

    // Common response builder

    private ResponseEntity<Map<String, Object>>
            buildResponse(HttpStatus status, String message) {

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("status", status.value());
        response.put("error", message);

        return ResponseEntity
                .status(status)
                .body(response);
    }
}