package exception;

public class RaceFullException extends RuntimeException {
    private final int statusCode;

    public RaceFullException(String message) {
        this(message, 409);
    }

    public RaceFullException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}