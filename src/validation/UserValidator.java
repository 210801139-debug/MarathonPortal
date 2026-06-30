package validation;

import exception.ValidationException;
import model.User;
import repository.UserRepository;
import util.Constants;
import util.PasswordUtil;

public final class UserValidator {
    private UserValidator() {
    }

    public static void validateRegistration(String username, String email, String password, int age) {
        if (username == null || username.isBlank()) {
            throw new ValidationException("Username is required");
        }
        if (email == null || !email.contains("@")) {
            throw new ValidationException("Email is invalid");
        }
        String domain = email.substring(email.indexOf('@') + 1).toLowerCase();
        if (!Constants.ALLOWED_EMAIL_DOMAINS.contains(domain)) {
            throw new ValidationException("Only gmail.com and yahoo.com emails are allowed");
        }
        if (UserRepository.getInstance().findByEmail(email).isPresent()) {
            throw new ValidationException("Email must be unique");
        }
        if (!PasswordUtil.isValidPassword(password)) {
            throw new ValidationException("Password must be at least 12 characters and include a special character");
        }
        if (age < Constants.MIN_AGE || age > Constants.MAX_AGE) {
            throw new ValidationException("Age must be between 18 and 40");
        }
    }

    public static void validateEditableProfile(User user, int age) {
        if (user == null) {
            throw new ValidationException("User cannot be null");
        }
        if (age < Constants.MIN_AGE || age > Constants.MAX_AGE) {
            throw new ValidationException("Age must be between 18 and 40");
        }
    }
}