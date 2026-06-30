package exception;

public class AuthenticationException extends RuntimeException {
    private final int statusCode;

    public AuthenticationException(String message) {
        this(message, 401);
    }

    public AuthenticationException(String message, int statusCode) {
        super(message);
        this.statusCode = statusCode;
    }

    public int getStatusCode() {
        return statusCode;
    }
}