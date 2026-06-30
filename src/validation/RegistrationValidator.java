package validation;

import exception.RaceFullException;
import exception.ValidationException;
import model.Race;
import model.TrainingLog;
import model.User;
import repository.RegistrationRepository;
import repository.TrainingLogRepository;
import util.Constants;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public final class RegistrationValidator {
    private RegistrationValidator() {
    }

    public static void validate(User user, Race race) {
        if (user == null) {
            throw new ValidationException("User is required");
        }
        if (race == null) {
            throw new ValidationException("Race is required");
        }
        if (!race.isActive() || !race.isRegistrationOpen() || race.isCancelled()) {
            throw new ValidationException("Registration is closed for this race");
        }
        if (race.getRegisteredCount() >= race.getCapacity()) {
            throw new RaceFullException("Race is at full capacity");
        }
        long hoursUntilRace = Duration.between(LocalDateTime.now(), race.getStartDateTime()).toHours();
        if (hoursUntilRace < Constants.MIN_REGISTRATION_HOURS_AHEAD) {
            throw new ValidationException("Registration must be at least 48 hours before race start time");
        }
        if (RegistrationRepository.getInstance().findByUserAndRace(user.getId(), race.getId()).isPresent()) {
            throw new ValidationException("User already registered for this race");
        }
        List<TrainingLog> logs = TrainingLogRepository.getInstance().findByUserId(user.getId()).stream()
                .filter(log -> log.getLogDate().isAfter(java.time.LocalDate.now().minusDays(30)))
                .toList();
        if (logs.size() < 5) {
            throw new ValidationException("Runner must have at least 5 training logs in the last 30 days");
        }
        boolean sameDayRegistration = RegistrationRepository.getInstance().findByUserId(user.getId()).stream()
                .map(existing -> repository.RaceRepository.getInstance().findById(existing.getRaceId()).orElse(null))
                .filter(existingRace -> existingRace != null)
                .anyMatch(existingRace -> existingRace.getStartDateTime().toLocalDate()
                        .equals(race.getStartDateTime().toLocalDate()));
        if (sameDayRegistration) {
            throw new ValidationException("Cannot register for two races on the same day");
        }
    }
}