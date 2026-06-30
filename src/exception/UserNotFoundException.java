package exception;

public class UserNotFoundException extends RuntimeException {
    private final int statusCode;

    public UserNotFoundException(String message) {
        this(message, 404);
    }

    public UserNotFoundException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}