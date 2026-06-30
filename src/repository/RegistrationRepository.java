package repository;

import database.DataStore;
import model.Registration;

import java.util.List;
import java.util.Optional;

public final class RegistrationRepository {
    private static final RegistrationRepository INSTANCE = new RegistrationRepository();
    private final DataStore store = DataStore.getInstance();

    private RegistrationRepository() {
    }

    public static RegistrationRepository getInstance() {
        return INSTANCE;
    }

    public Registration save(Registration registration) {
        store.getRegistrations().removeIf(existing -> existing.getId() == registration.getId());
        store.getRegistrations().add(registration);
        return registration;
    }

    public List<Registration> findAll() {
        return store.getRegistrations();
    }

    public Optional<Registration> findById(int id) {
        return store.getRegistrations().stream().filter(registration -> registration.getId() == id).findFirst();
    }

    public List<Registration> findByUserId(int userId) {
        return store.getRegistrations().stream().filter(registration -> registration.getUserId() == userId).toList();
    }

    public List<Registration> findByRaceId(int raceId) {
        return store.getRegistrations().stream().filter(registration -> registration.getRaceId() == raceId).toList();
    }

    public Optional<Registration> findByUserAndRace(int userId, int raceId) {
        return store.getRegistrations().stream()
                .filter(registration -> registration.getUserId() == userId && registration.getRaceId() == raceId)
                .findFirst();
    }
}