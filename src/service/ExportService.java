package service;

import exception.ValidationException;
import model.Race;
// import model.TrainingLog;
import model.User;
import repository.TrainingLogRepository;
import util.CSVExporter;
import util.PDFExporter;

import java.util.List;

public final class ExportService {
    private static final ExportService INSTANCE = new ExportService();

    private ExportService() {
    }

    public static ExportService getInstance() {
        return INSTANCE;
    }

    public void exportAll(User actor) {
        ensureAdmin(actor);
        exportUsers();
        exportRaces();
        exportPosts();
        exportTrainingLogs();
    }

    public void exportUsers() {
        List<List<String>> rows = UserService.getInstance().getAllUsers().stream()
                .map(user -> List.of(String.valueOf(user.getId()), user.getUsername(), user.getEmail(), user.getRole(),
                        user.getAccountStatus(), String.valueOf(user.getMarathonPoints())))
                .toList();
        CSVExporter.export("exports/users.csv", List.of("id", "username", "email", "role", "status", "points"), rows);
    }

    public void exportRaces() {
        List<List<String>> rows = repository.RaceRepository.getInstance().findAll().stream()
                .map(this::raceRow)
                .toList();
        CSVExporter.export("exports/races.csv",
                List.of("id", "name", "start", "location", "distance", "open", "active"), rows);
    }

    public void exportPosts() {
        List<List<String>> rows = ForumService.getInstance().getAllPosts().stream()
                .map(post -> List.of(String.valueOf(post.getId()), String.valueOf(post.getUserId()),
                        String.valueOf(post.isApproved()), String.valueOf(post.isFlagged()), post.getContent()))
                .toList();
        CSVExporter.export("exports/posts.csv", List.of("id", "userId", "approved", "flagged", "content"), rows);
    }

    public void exportTrainingLogs() {
        List<List<String>> rows = TrainingLogRepository.getInstance().findAll().stream()
                .map(log -> List.of(String.valueOf(log.getId()), String.valueOf(log.getUserId()),
                        String.valueOf(log.getLogDate()), String.valueOf(log.getDistanceKm()),
                        String.valueOf(log.getDurationMinutes()), String.valueOf(log.isFlagged()),
                        log.getFlagReason() == null ? "" : log.getFlagReason()))
                .toList();
        CSVExporter.export("exports/traininglogs.csv",
                List.of("id", "userId", "date", "distanceKm", "durationMinutes", "flagged", "flagReason"), rows);
    }

    public void exportAnalyticsPdf() {
        PDFExporter.exportReport("exports/analytics.pdf", "Marathon Runner Portal Analytics",
                AnalyticsService.getInstance().buildDashboard().getSummaryLines());
    }

    private List<String> raceRow(Race race) {
        return List.of(String.valueOf(race.getId()), race.getName(), util.DateUtil.format(race.getStartDateTime()),
                race.getLocation(), race.getDistance(), String.valueOf(race.isRegistrationOpen()),
                String.valueOf(race.isActive()));
    }

    private void ensureAdmin(User actor) {
        if (actor == null || !"ADMIN".equalsIgnoreCase(actor.getRole())) {
            throw new ValidationException("Only admin can request exports", 403);
        }
    }
}