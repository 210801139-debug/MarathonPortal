package service;

import exception.ValidationException;
import model.Race;
import model.Registration;
import model.User;
import repository.RaceRepository;
import repository.RegistrationRepository;
import repository.TrainingLogRepository;
import util.Constants;
import validation.RegistrationValidator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class RegistrationService {
    private static final RegistrationService INSTANCE = new RegistrationService();
    private final RegistrationRepository registrationRepository = RegistrationRepository.getInstance();

    private RegistrationService() {
    }

    public static RegistrationService getInstance() {
        return INSTANCE;
    }

    public Registration register(User user, Race race) {
        RegistrationValidator.validate(user, race);
        int pointsCharged = 0;
        long daysUntilRace = java.time.Duration.between(LocalDateTime.now(), race.getStartDateTime()).toDays();
        if (daysUntilRace <= 7) {
            if (user.getMarathonPoints() < Constants.REGISTRATION_POINT_PENALTY) {
                throw new ValidationException("Not enough marathon points for the late registration penalty");
            }
            user.deductMarathonPoints(Constants.REGISTRATION_POINT_PENALTY);
            pointsCharged = Constants.REGISTRATION_POINT_PENALTY;
        }
        Registration registration = new Registration(database.DataStore.getInstance().nextRegistrationId(),
                user.getId(), race.getId(), "CONFIRMED");
        registration.setPointsCharged(pointsCharged);
        registrationRepository.save(registration);
        race.incrementRegisteredCount();
        RaceRepository.getInstance().save(race);
        UserService.getInstance().getById(user.getId()).setMarathonPoints(user.getMarathonPoints());
        audit("REGISTER_RACE", "User " + user.getEmail() + " registered for race " + race.getName());
        return registration;
    }

    public List<Registration> getRegistrationsForUser(int userId) {
        return registrationRepository.findByUserId(userId);
    }

    public List<Registration> getRegistrationsForRace(int raceId) {
        return registrationRepository.findByRaceId(raceId);
    }

    public void refundRacePoints(int raceId) {
        registrationRepository.findByRaceId(raceId).forEach(registration -> {
            User user = UserService.getInstance().getById(registration.getUserId());
            if (registration.getPointsCharged() > 0) {
                user.addMarathonPoints(registration.getPointsCharged());
            }
        });
        audit("REFUND", "Refunded points for cancelled race " + raceId);
    }

    public long countTrainingLogsInLast30Days(int userId) {
        return TrainingLogRepository.getInstance().findByUserId(userId).stream()
                .filter(log -> log.getLogDate().isAfter(LocalDate.now().minusDays(30)))
                .count();
    }

    public boolean hasSameDayRace(int userId, Race race) {
        return registrationRepository.findByUserId(userId).stream()
                .map(existing -> RaceRepository.getInstance().findById(existing.getRaceId()).orElse(null))
                .filter(existingRace -> existingRace != null)
                .anyMatch(existingRace -> existingRace.getStartDateTime().toLocalDate()
                        .equals(race.getStartDateTime().toLocalDate()));
    }

    private void audit(String action, String details) {
        String log = LocalDateTime.now() + " | " + action + " | " + details;
        database.DataStore.getInstance().addAuditLog(log);
        util.FileUtil.appendLine("data/auditlogs.txt", log);
    }
}