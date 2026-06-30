package repository;

import database.DataStore;
import model.TrainingLog;

import java.util.List;
import java.util.Optional;

public final class TrainingLogRepository {
    private static final TrainingLogRepository INSTANCE = new TrainingLogRepository();
    private final DataStore store = DataStore.getInstance();

    private TrainingLogRepository() {
    }

    public static TrainingLogRepository getInstance() {
        return INSTANCE;
    }

    public TrainingLog save(TrainingLog log) {
        store.getTrainingLogs().removeIf(existing -> existing.getId() == log.getId());
        store.getTrainingLogs().add(log);
        return log;
    }

    public Optional<TrainingLog> findById(int id) {
        return store.getTrainingLogs().stream().filter(log -> log.getId() == id).findFirst();
    }

    public List<TrainingLog> findAll() {
        return store.getTrainingLogs();
    }

    public List<TrainingLog> findByUserId(int userId) {
        return store.getTrainingLogs().stream().filter(log -> log.getUserId() == userId).toList();
    }
}