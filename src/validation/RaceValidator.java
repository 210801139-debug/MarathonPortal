package validation;

import exception.ValidationException;
import model.Race;
import repository.RaceRepository;
import util.Constants;

import java.time.LocalDateTime;

public final class RaceValidator {
    private RaceValidator() {
    }

    public static void validateRace(String name, LocalDateTime startDateTime, String distance, int capacity) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Race name is required");
        }
        if (startDateTime.isBefore(LocalDateTime.now().plusDays(Constants.MIN_RACE_DAYS_AHEAD))) {
            throw new ValidationException("Race dates must be at least 7 days in the future");
        }
        if (!Constants.DISTANCES.contains(distance)) {
            throw new ValidationException("Distance must be 5K, 10K, Half, or Full Marathon");
        }
        if (capacity <= 0) {
            throw new ValidationException("Capacity must be greater than zero");
        }
        if (RaceRepository.getInstance().findByNameAndYear(name, startDateTime.getYear()).isPresent()) {
            throw new ValidationException("Race names must be unique per year");
        }
    }

    public static void validateEditWindow(Race race) {
        long hoursUntilStart = java.time.Duration.between(LocalDateTime.now(), race.getStartDateTime()).toHours();
        if (hoursUntilStart < 24) {
            throw new ValidationException("Admins cannot modify races less than 24 hours before start time");
        }
    }
}