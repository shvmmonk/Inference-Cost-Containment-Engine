package Inference.Cost.Containment.Engine.demo.exception;

public class GroqApiException extends RuntimeException {

    private final int statusCode;

    public GroqApiException(int statusCode, String message) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}