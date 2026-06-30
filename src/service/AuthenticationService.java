package service;

import exception.AuthenticationException;
import exception.UserNotFoundException;
import model.User;
import repository.UserRepository;
import util.Constants;
import util.PasswordUtil;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

public final class AuthenticationService {
    private static final AuthenticationService INSTANCE = new AuthenticationService();
    private final UserRepository userRepository = UserRepository.getInstance();
    private final Map<Integer, LocalDateTime> sessions = new HashMap<>();

    private AuthenticationService() {
    }

    public static AuthenticationService getInstance() {
        return INSTANCE;
    }

    public User login(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User data not found in the database", 404));
        if (!user.isEmailVerified()) {
            throw new AuthenticationException("Email must be verified before login", 403);
        }
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now())) {
            throw new AuthenticationException("Account locked until " + user.getLockedUntil(), 423);
        }
        if (!PasswordUtil.matches(password, user.getPasswordHash())) {
            user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
            if (user.getFailedLoginAttempts() >= Constants.MAX_FAILED_LOGIN_ATTEMPTS) {
                user.setLockedUntil(LocalDateTime.now().plusMinutes(Constants.LOCK_MINUTES));
                user.setAccountStatus(Constants.ACCOUNT_LOCKED);
            }
            userRepository.save(user);
            audit("FAILED_LOGIN", email + " failed login attempt " + user.getFailedLoginAttempts());
            throw new AuthenticationException("Invalid credentials", 401);
        }
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        user.setAccountStatus(Constants.ACCOUNT_VERIFIED);
        userRepository.save(user);
        sessions.put(user.getId(), LocalDateTime.now());
        audit("LOGIN", email + " logged in");
        return user;
    }

    public boolean isSessionActive(User user) {
        LocalDateTime lastActivity = sessions.get(user.getId());
        return lastActivity != null
                && lastActivity.isAfter(LocalDateTime.now().minusMinutes(Constants.SESSION_MINUTES));
    }

    public void touch(User user) {
        sessions.put(user.getId(), LocalDateTime.now());
    }

    public void logout(User user) {
        sessions.remove(user.getId());
        audit("LOGOUT", user.getEmail() + " logged out");
    }

    private void audit(String action, String details) {
        String log = LocalDateTime.now() + " | " + action + " | " + details;
        database.DataStore.getInstance().addAuditLog(log);
        util.FileUtil.appendLine("data/auditlogs.txt", log);
    }
}