package repository;

import database.DataStore;
import model.Race;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public final class RaceRepository {
    private static final RaceRepository INSTANCE = new RaceRepository();
    private final DataStore store = DataStore.getInstance();

    private RaceRepository() {
    }

    public static RaceRepository getInstance() {
        return INSTANCE;
    }

    public Race save(Race race) {
        store.getRaces().removeIf(existing -> existing.getId() == race.getId());
        store.getRaces().add(race);
        return race;
    }

    public Optional<Race> findById(int id) {
        return store.getRaces().stream().filter(race -> race.getId() == id).findFirst();
    }

    public List<Race> findAll() {
        return store.getRaces();
    }

    public Optional<Race> findByNameAndYear(String name, int year) {
        return store.getRaces().stream()
                .filter(race -> race.getName().equalsIgnoreCase(name) && race.getStartDateTime().getYear() == year)
                .findFirst();
    }

    public List<Race> findByDate(LocalDate date) {
        return store.getRaces().stream().filter(race -> race.getStartDateTime().toLocalDate().equals(date)).toList();
    }
}