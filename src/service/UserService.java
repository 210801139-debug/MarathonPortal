package service;

import exception.UserNotFoundException;
import exception.ValidationException;
import model.Admin;
import model.Runner;
import model.User;
import repository.UserRepository;
import util.Constants;
import util.PasswordUtil;
import validation.UserValidator;

import java.time.LocalDateTime;
import java.util.List;

public final class UserService {
    private static final UserService INSTANCE = new UserService();
    private final UserRepository userRepository = UserRepository.getInstance();

    private UserService() {
    }

    public static UserService getInstance() {
        return INSTANCE;
    }

    public User registerUser(String role, String username, String email, String password, String firstName,
            String lastName, int age) {
        UserValidator.validateRegistration(username, email, password, age);
        int id = database.DataStore.getInstance().nextUserId();
        String hashedPassword = PasswordUtil.hash(password);
        User user;
        if (Constants.ROLE_ADMIN.equalsIgnoreCase(role)) {
            user = new Admin(id, username, email, hashedPassword, firstName, lastName, age, Constants.ACCOUNT_PENDING);
        } else {
            user = new Runner(id, username, email, hashedPassword, firstName, lastName, age, Constants.ACCOUNT_PENDING);
            user.addMarathonPoints(Constants.RACE_POINTS_CREDIT);
        }
        user.setEmailVerified(false);
        user.setAccountStatus(Constants.ACCOUNT_PENDING);
        userRepository.save(user);
        audit("REGISTER", "Created user " + email);
        return user;
    }

    public User verifyEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found while verifying email"));
        user.setEmailVerified(true);
        user.setAccountStatus(Constants.ACCOUNT_VERIFIED);
        userRepository.save(user);
        audit("VERIFY", "Verified email for " + email);
        return user;
    }

    public User updateProfile(int userId, String firstName, String lastName, int age, String password) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found"));
        UserValidator.validateEditableProfile(user, age);
        if (firstName != null && !firstName.isBlank()) {
            user.setFirstName(firstName);
        }
        if (lastName != null && !lastName.isBlank()) {
            user.setLastName(lastName);
        }
        user.setAge(age);
        if (password != null && !password.isBlank()) {
            if (!PasswordUtil.isValidPassword(password)) {
                throw new ValidationException(
                        "Password must be at least 12 characters and include a special character");
            }
            user.setPasswordHash(PasswordUtil.hash(password));
        }
        user.touch();
        userRepository.save(user);
        audit("UPDATE_PROFILE", "Updated profile for user " + userId);
        return user;
    }

    public User getByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User data not found in the database", 404));
    }

    public User getById(int id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("User data not found in the database", 404));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    private void audit(String action, String details) {
        String log = LocalDateTime.now() + " | " + action + " | " + details;
        database.DataStore.getInstance().addAuditLog(log);
        util.FileUtil.appendLine("data/auditlogs.txt", log);
    }
}