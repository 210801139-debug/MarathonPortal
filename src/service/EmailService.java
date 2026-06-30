package service;

import model.User;

import java.time.LocalDateTime;

public final class EmailService {
    private static final EmailService INSTANCE = new EmailService();

    private EmailService() {
    }

    public static EmailService getInstance() {
        return INSTANCE;
    }

    public void sendVerificationEmail(User user) {
        boolean delivered = false;
        for (int attempt = 1; attempt <= 3; attempt++) {
            audit("EMAIL_ATTEMPT", "Verification email attempt " + attempt + " for " + user.getEmail());
            if (attempt == 3) {
                delivered = true;
            }
        }
        audit(delivered ? "EMAIL_SENT" : "EMAIL_FAILED", "Verification email status for " + user.getEmail());
    }

    private void audit(String action, String details) {
        String log = LocalDateTime.now() + " | " + action + " | " + details;
        database.DataStore.getInstance().addAuditLog(log);
        util.FileUtil.appendLine("data/auditlogs.txt", log);
    }
}