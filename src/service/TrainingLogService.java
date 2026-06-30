package service;

import exception.ValidationException;
import model.TrainingLog;
import model.User;
import repository.TrainingLogRepository;
import validation.TrainingLogValidator;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class TrainingLogService {
    private static final TrainingLogService INSTANCE = new TrainingLogService();
    private final TrainingLogRepository trainingLogRepository = TrainingLogRepository.getInstance();

    private TrainingLogService() {
    }

    public static TrainingLogService getInstance() {
        return INSTANCE;
    }

    public TrainingLog createLog(User user, LocalDate date, double distanceKm, int durationMinutes) {
        TrainingLogValidator.validateNewLog(user.getId(), date, distanceKm, durationMinutes);
        TrainingLog log = new TrainingLog(database.DataStore.getInstance().nextTrainingLogId(), user.getId(), date,
                distanceKm, durationMinutes);
        double average = getAverageDistance(user.getId());
        if (average > 0 && distanceKm >= average * 10) {
            log.setFlagged(true);
            log.setFlagReason("Distance is 10x higher than the user's average");
        }
        trainingLogRepository.save(log);
        audit("CREATE_LOG", "Created training log for user " + user.getEmail());
        return log;
    }

    public TrainingLog editLog(int logId, LocalDate date, double distanceKm, int durationMinutes) {
        TrainingLog log = trainingLogRepository.findById(logId)
                .orElseThrow(() -> new ValidationException("Training log not found", 404));
        TrainingLogValidator.validateEditWindow(log);
        if (date != null) {
            log.setLogDate(date);
        }
        if (distanceKm > 0) {
            log.setDistanceKm(distanceKm);
        }
        if (durationMinutes > 0) {
            log.setDurationMinutes(durationMinutes);
        }
        log.touch();
        trainingLogRepository.save(log);
        audit("EDIT_LOG", "Edited training log " + logId);
        return log;
    }

    public List<TrainingLog> getLogsForUser(int userId) {
        return trainingLogRepository.findByUserId(userId);
    }

    public double getAverageDistance(int userId) {
        List<TrainingLog> logs = trainingLogRepository.findByUserId(userId);
        if (logs.isEmpty()) {
            return 0;
        }
        return logs.stream().mapToDouble(TrainingLog::getDistanceKm).average().orElse(0);
    }

    public String getRecencyLabel(TrainingLog log) {
        return util.DateUtil.recency(log.getCreatedAt());
    }

    public List<String> buildDashboardLines(int userId) {
        List<TrainingLog> logs = getLogsForUser(userId);
        double averagePace = logs.stream().mapToDouble(log -> log.getDurationMinutes() / log.getDistanceKm()).average()
                .orElse(0);
        double totalDistance = logs.stream().mapToDouble(TrainingLog::getDistanceKm).sum();
        return List.of(
                "Training logs: " + logs.size(),
                "Average pace: " + String.format("%.2f", averagePace) + " min/km",
                "Total distance: " + String.format("%.2f", totalDistance) + " km",
                "Average distance: " + String.format("%.2f", getAverageDistance(userId)) + " km");
    }

    public List<String> getPersonalBestLines(int userId) {
        java.util.Map<String, Double> bestPaceByBucket = new java.util.LinkedHashMap<>();
        bestPaceByBucket.put("5K", Double.POSITIVE_INFINITY);
        bestPaceByBucket.put("10K", Double.POSITIVE_INFINITY);
        bestPaceByBucket.put("Half", Double.POSITIVE_INFINITY);
        bestPaceByBucket.put("Full Marathon", Double.POSITIVE_INFINITY);

        for (TrainingLog log : getLogsForUser(userId)) {
            String bucket = bucketForDistance(log.getDistanceKm());
            double pace = log.getDurationMinutes() / log.getDistanceKm();
            bestPaceByBucket.put(bucket, Math.min(bestPaceByBucket.get(bucket), pace));
        }

        return bestPaceByBucket.entrySet().stream()
                .map(entry -> entry.getKey() + ": "
                        + (Double.isInfinite(entry.getValue()) ? "n/a"
                                : String.format("%.2f", entry.getValue()) + " min/km"))
                .toList();
    }

    private String bucketForDistance(double distanceKm) {
        if (distanceKm <= 5) {
            return "5K";
        }
        if (distanceKm <= 10) {
            return "10K";
        }
        if (distanceKm <= 21.1) {
            return "Half";
        }
        return "Full Marathon";
    }

    private void audit(String action, String details) {
        String log = LocalDateTime.now() + " | " + action + " | " + details;
        database.DataStore.getInstance().addAuditLog(log);
        util.FileUtil.appendLine("data/auditlogs.txt", log);
    }
}