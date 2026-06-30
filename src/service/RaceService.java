package service;

import exception.ValidationException;
import model.Race;
import model.User;
import repository.RaceRepository;
import repository.RegistrationRepository;
import util.Constants;
import validation.RaceValidator;

import java.time.LocalDateTime;
import java.util.List;

public final class RaceService {
    private static final RaceService INSTANCE = new RaceService();
    private final RaceRepository raceRepository = RaceRepository.getInstance();

    private RaceService() {
    }

    public static RaceService getInstance() {
        return INSTANCE;
    }

    public Race addRace(String name, LocalDateTime startDateTime, String location, String distance, int capacity) {
        RaceValidator.validateRace(name, startDateTime, distance, capacity);
        Race race = new Race(database.DataStore.getInstance().nextRaceId(), name, startDateTime, location, distance,
                true, true, capacity);
        raceRepository.save(race);
        audit("ADD_RACE", "Created race " + name);
        return race;
    }

    public Race editRace(int raceId, String name, LocalDateTime startDateTime, String location, String distance,
            int capacity, boolean registrationOpen, boolean active) {
        Race race = raceRepository.findById(raceId).orElseThrow(() -> new ValidationException("Race not found", 404));
        RaceValidator.validateEditWindow(race);
        if (name != null && !name.isBlank()) {
            race.setName(name);
        }
        if (startDateTime != null) {
            race.setStartDateTime(startDateTime);
        }
        if (location != null && !location.isBlank()) {
            race.setLocation(location);
        }
        if (distance != null && !distance.isBlank()) {
            race.setDistance(distance);
        }
        if (capacity > 0) {
            race.setCapacity(capacity);
        }
        race.setRegistrationOpen(registrationOpen);
        race.setActive(active);
        race.touch();
        raceRepository.save(race);
        audit("EDIT_RACE", "Updated race " + raceId);
        return race;
    }

    public void deactivateRace(int raceId) {
        Race race = raceRepository.findById(raceId).orElseThrow(() -> new ValidationException("Race not found", 404));
        race.setActive(false);
        race.setRegistrationOpen(false);
        raceRepository.save(race);
        audit("DEACTIVATE_RACE", "Deactivated race " + raceId);
    }

    public void deleteRace(int raceId) {
        if (!RegistrationRepository.getInstance().findByRaceId(raceId).isEmpty()) {
            throw new ValidationException("Cannot delete a race if registrations exist. Use deactivate instead.");
        }
        deactivateRace(raceId);
    }

    public List<Race> listOpenRacesForRunner(User user, String locationFilter, String distanceFilter) {
        return raceRepository.findAll().stream()
                .filter(Race::isActive)
                .filter(Race::isRegistrationOpen)
                .filter(race -> !race.isCancelled())
                .filter(race -> race.getStartDateTime()
                        .isAfter(LocalDateTime.now().plusHours(Constants.MIN_REGISTRATION_HOURS_AHEAD)))
                .filter(race -> locationFilter == null || locationFilter.isBlank()
                        || race.getLocation().equalsIgnoreCase(locationFilter))
                .filter(race -> distanceFilter == null || distanceFilter.isBlank()
                        || race.getDistance().equalsIgnoreCase(distanceFilter))
                .filter(race -> RegistrationRepository.getInstance().findByUserAndRace(user.getId(), race.getId())
                        .isEmpty())
                .toList();
    }

    public List<Race> listOpenRaces(String locationFilter, String distanceFilter) {
        return raceRepository.findAll().stream()
                .filter(Race::isActive)
                .filter(Race::isRegistrationOpen)
                .filter(race -> !race.isCancelled())
                .filter(race -> race.getStartDateTime()
                        .isAfter(LocalDateTime.now().plusHours(Constants.MIN_REGISTRATION_HOURS_AHEAD)))
                .filter(race -> locationFilter == null || locationFilter.isBlank()
                        || race.getLocation().equalsIgnoreCase(locationFilter))
                .filter(race -> distanceFilter == null || distanceFilter.isBlank()
                        || race.getDistance().equalsIgnoreCase(distanceFilter))
                .toList();
    }

    public void closeRegistrationWindows() {
        raceRepository.findAll().forEach(race -> {
            long hoursUntilStart = java.time.Duration.between(LocalDateTime.now(), race.getStartDateTime()).toHours();
            if (hoursUntilStart <= Constants.MIN_REGISTRATION_HOURS_AHEAD) {
                race.setRegistrationOpen(false);
                raceRepository.save(race);
            }
        });
        audit("SCHEDULED_JOB", "Closed registration windows where needed");
    }

    public void cancelForWeather(int raceId) {
        Race race = raceRepository.findById(raceId).orElseThrow(() -> new ValidationException("Race not found", 404));
        race.setCancelled(true);
        race.setRegistrationOpen(false);
        race.setActive(false);
        race.setCancellationReason("Cancelled due to weather");
        raceRepository.save(race);
        RegistrationService.getInstance().refundRacePoints(raceId);
        audit("CANCEL_RACE", "Cancelled race " + raceId + " due to weather");
    }

    private void audit(String action, String details) {
        String log = LocalDateTime.now() + " | " + action + " | " + details;
        database.DataStore.getInstance().addAuditLog(log);
        util.FileUtil.appendLine("data/auditlogs.txt", log);
    }
}