package exception;

public class DuplicateEntryException extends RuntimeException {
    private final int statusCode;

    public DuplicateEntryException(String message) {
        this(message, 409);
    }

    public DuplicateEntryException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}