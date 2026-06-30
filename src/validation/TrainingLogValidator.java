package validation;

import exception.DuplicateEntryException;
import exception.ValidationException;
import model.TrainingLog;
import repository.TrainingLogRepository;
import util.Constants;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class TrainingLogValidator {
    private TrainingLogValidator() {
    }

    public static void validateNewLog(int userId, LocalDate date, double distanceKm, int durationMinutes) {
        if (date.isAfter(LocalDate.now())) {
            throw new ValidationException("No future dates allowed");
        }
        if (distanceKm < Constants.MIN_TRAINING_DISTANCE_KM || distanceKm > Constants.MAX_TRAINING_DISTANCE_KM) {
            throw new ValidationException("Distance must be between 1 km and 100 km");
        }
        if (durationMinutes <= 0) {
            throw new ValidationException("Duration must be positive");
        }
        double pace = durationMinutes / distanceKm;
        if (pace < 3 || pace > 10) {
            throw new ValidationException("Pace is unrealistic; must be between 3 and 10 min/km");
        }
        boolean duplicate = TrainingLogRepository.getInstance().findByUserId(userId).stream()
                .anyMatch(log -> log.getLogDate().equals(date) && log.getDistanceKm() == distanceKm);
        if (duplicate) {
            throw new DuplicateEntryException("Duplicate logs with same date and distance are rejected");
        }
    }

    public static void validateEditWindow(TrainingLog log) {
        if (Duration.between(log.getCreatedAt(), LocalDateTime.now()).toDays() > Constants.MAX_DAYS_TO_EDIT_LOG) {
            throw new ValidationException("Logs older than 6 months cannot be edited");
        }
    }
}