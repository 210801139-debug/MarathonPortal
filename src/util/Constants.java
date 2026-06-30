package util;

import java.util.Set;

public final class Constants {
    private Constants() {
    }

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_RUNNER = "RUNNER";

    public static final String ACCOUNT_PENDING = "Pending";
    public static final String ACCOUNT_VERIFIED = "Verified";
    public static final String ACCOUNT_LOCKED = "Locked";

    public static final Set<String> ALLOWED_EMAIL_DOMAINS = Set.of("gmail.com", "yahoo.com");
    public static final Set<String> DISTANCES = Set.of("5K", "10K", "Half", "Full Marathon");

    public static final int MAX_FAILED_LOGIN_ATTEMPTS = 5;
    public static final int LOCK_MINUTES = 30;
    public static final int SESSION_MINUTES = 60;
    public static final int MIN_PASSWORD_LENGTH = 12;
    public static final int MIN_AGE = 18;
    public static final int MAX_AGE = 40;
    public static final int MAX_TRAINING_DISTANCE_KM = 100;
    public static final int MIN_TRAINING_DISTANCE_KM = 1;
    public static final int MAX_DAYS_TO_EDIT_LOG = 183;
    public static final int MIN_RACE_DAYS_AHEAD = 7;
    public static final int MIN_REGISTRATION_HOURS_AHEAD = 48;
    public static final int REGISTRATION_POINT_PENALTY = 50;
    public static final int RACE_POINTS_CREDIT = 500;
    public static final int TEMP_BAN_DAYS = 7;
}