package database;

import model.Admin;
import model.Race;
import model.Runner;
import model.TrainingLog;
import model.User;
import repository.RaceRepository;
import repository.TrainingLogRepository;
import repository.UserRepository;
import service.EmailService;
import util.Constants;
import util.PasswordUtil;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class SampleData {
    private static boolean seeded;

    private SampleData() {
    }

    public static void seed() {
        if (seeded) {
            return;
        }
        DataStore store = DataStore.getInstance();
        UserRepository users = UserRepository.getInstance();
        RaceRepository races = RaceRepository.getInstance();
        TrainingLogRepository logs = TrainingLogRepository.getInstance();

        User admin = new Admin(store.nextUserId(), "admin1", "admin1@gmail.com", PasswordUtil.hash("Admin@123456"),
                "Admin", "One", 32, Constants.ACCOUNT_VERIFIED);
        admin.setEmailVerified(true);
        users.save(admin);

        User runner = new Runner(store.nextUserId(), "runner1", "runner1@yahoo.com", PasswordUtil.hash("Runner@123456"),
                "Runner", "One", 27, Constants.ACCOUNT_VERIFIED);
        runner.setEmailVerified(true);
        runner.addMarathonPoints(Constants.RACE_POINTS_CREDIT);
        users.save(runner);

        Race race = new Race(store.nextRaceId(), "City Marathon", LocalDateTime.now().plusDays(14), "Mumbai", "Half",
                true, true, 100);
        races.save(race);

        for (int index = 0; index < 5; index++) {
            logs.save(new TrainingLog(store.nextTrainingLogId(), runner.getId(), LocalDate.now().minusDays(index + 1),
                    5 + index, 30 + index * 2));
        }

        EmailService.getInstance().sendVerificationEmail(runner);
        seeded = true;
    }
}