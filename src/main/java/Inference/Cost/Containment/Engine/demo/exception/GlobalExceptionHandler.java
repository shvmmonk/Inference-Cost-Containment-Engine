package Inference.Cost.Containment.Engine.demo.exception;

import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.Map;
import java.util.LinkedHashMap;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> handleValidationException(
            MethodArgumentNotValidException exception) {

        Map<String, String> errors = new LinkedHashMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.put(
                                error.getField(),
                                error.getDefaultMessage()
                        )
                );

        Map<String, Object> response = new LinkedHashMap<>();

        response.put("status", 400);
        response.put("error", "Validation Failed");
        response.put("errors", errors);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(response);
    }

    @ExceptionHandler(GroqApiException.class)
    public ResponseEntity<Map<String, Object>> handleGroqException(
            GroqApiException exception) {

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

        return ResponseEntity
                .status(status)
                .body(response);
    }
}