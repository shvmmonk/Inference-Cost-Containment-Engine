package Inference.Cost.Containment.Engine.demo.exception;

public class GroqApiException extends RuntimeException {

    private final int statusCode;
    private final String retryAfter;

    public GroqApiException(int statusCode, String message) {
        this(statusCode, message, null);
    }

    public GroqApiException(int statusCode,
                            String message,
                            String retryAfter) {

        super(message);
        this.statusCode = statusCode;
        this.retryAfter = retryAfter;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getRetryAfter() {
        return retryAfter;
    }
}