package exception;

public class ValidationException extends RuntimeException {
    private final int statusCode;

    public ValidationException(String message) {
        this(message, 400);
    }

    public ValidationException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}