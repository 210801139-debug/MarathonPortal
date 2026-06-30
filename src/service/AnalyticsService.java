package service;

import model.Analytics;
import model.Race;
import model.User;
import repository.ForumRepository;
import repository.RaceRepository;
import repository.RegistrationRepository;
import repository.TrainingLogRepository;
import repository.UserRepository;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

public final class AnalyticsService {
    private static final AnalyticsService INSTANCE = new AnalyticsService();

    private AnalyticsService() {
    }

    public static AnalyticsService getInstance() {
        return INSTANCE;
    }

    public Analytics buildDashboard() {
        Analytics analytics = new Analytics();
        analytics.addLine("Total users: " + UserRepository.getInstance().findAll().size());
        analytics.addLine("Total races: " + RaceRepository.getInstance().findAll().size());
        analytics.addLine("Total registrations: " + RegistrationRepository.getInstance().findAll().size());
        analytics.addLine("Pending posts: " + ForumRepository.getInstance().findPending().size());
        analytics.addLine("Approved posts: " + ForumRepository.getInstance().findAll().stream()
                .filter(post -> post.isApproved() && !post.isDeleted()).count());
        analytics.addLine("Average training distance per user:");
        UserRepository.getInstance().findAll().forEach(user -> analytics.addLine(" - " + user.getUsername() + ": "
                + String.format("%.2f", TrainingLogService.getInstance().getAverageDistance(user.getId())) + " km"));
        analytics.addLine("Total registered runners per race:");
        for (Race race : RaceRepository.getInstance().findAll()) {
            analytics.addLine(" - " + race.getName() + ": "
                    + RegistrationRepository.getInstance().findByRaceId(race.getId()).size());
        }
        analytics.addLine("Top 3 runners by marathon points:");
        List<User> top = UserRepository.getInstance().findAll().stream()
                .filter(user -> "RUNNER".equalsIgnoreCase(user.getRole()))
                .sorted(Comparator.comparingInt(User::getMarathonPoints).reversed())
                .limit(3)
                .toList();
        for (User runner : top) {
            analytics.addLine(" - " + runner.getUsername() + " (" + runner.getMarathonPoints() + " points)");
        }
        updateInactivityFlags();
        return analytics;
    }

    public void updateInactivityFlags() {
        UserRepository.getInstance().findAll().forEach(user -> {
            if (TrainingLogRepository.getInstance().findByUserId(user.getId()).stream()
                    .noneMatch(log -> log.getLogDate().isAfter(LocalDate.now().minusDays(45)))) {
                user.setRiskFlagged(true);
                user.setRiskFlagReason("Injury risk: stopped training recently");
            }
        });
    }
}