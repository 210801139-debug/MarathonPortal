package menu;

import model.ForumPost;
import model.Race;
import model.Registration;
import model.TrainingLog;
import model.User;
// import service.AnalyticsService;
import service.AuthenticationService;
import service.ForumService;
import service.RaceService;
import service.RegistrationService;
import service.TrainingLogService;
import service.UserService;
import util.ConsolePrinter;

import java.time.LocalDate;
import java.util.Scanner;

public class RunnerMenu {
    private final Scanner scanner;
    private final User runner;

    public RunnerMenu(Scanner scanner, User runner) {
        this.scanner = scanner;
        this.runner = runner;
    }

    public void show() {
        while (true) {
            if (!AuthenticationService.getInstance().isSessionActive(runner)) {
                System.out.println("Session expired after 1 hour of inactivity.");
                AuthenticationService.getInstance().logout(runner);
                return;
            }
            ConsolePrinter.printHeader("Runner Dashboard");
            System.out.println("1. View Profile");
            System.out.println("2. Browse Races");
            System.out.println("3. Register for Race");
            System.out.println("4. Add Training Log");
            System.out.println("5. Edit Training Log");
            System.out.println("6. View Training Dashboard");
            System.out.println("7. Create Forum Post");
            System.out.println("8. View Past Races");
            System.out.println("0. Logout");
            System.out.print("Choose: ");
            switch (scanner.nextLine()) {
                case "1" -> System.out.println(UserService.getInstance().getById(runner.getId()).toProfileString());
                case "2" -> browseRaces();
                case "3" -> registerForRace();
                case "4" -> addTrainingLog();
                case "5" -> editTrainingLog();
                case "6" ->
                    TrainingLogService.getInstance().buildDashboardLines(runner.getId()).forEach(System.out::println);
                case "7" -> createForumPost();
                case "8" -> viewPastRaces();
                case "0" -> {
                    AuthenticationService.getInstance().logout(runner);
                    return;
                }
                default -> System.out.println("Invalid option");
            }
            AuthenticationService.getInstance().touch(runner);
        }
    }

    private void browseRaces() {
        System.out.print("Filter location (blank for all): ");
        String location = scanner.nextLine();
        System.out.print("Filter distance (blank for all): ");
        String distance = scanner.nextLine();
        RaceService.getInstance().listOpenRacesForRunner(runner, location, distance)
                .forEach(race -> System.out.println(race.toDisplayString()));
    }

    private void registerForRace() {
        System.out.print("Race id: ");
        int raceId = Integer.parseInt(scanner.nextLine());
        Race race = RaceService.getInstance().listOpenRacesForRunner(runner, "", "").stream()
                .filter(item -> item.getId() == raceId).findFirst().orElseThrow();
        Registration registration = RegistrationService.getInstance().register(runner, race);
        System.out.println("Registration completed: " + registration.getId());
    }

    private void addTrainingLog() {
        System.out.print("Log date (yyyy-MM-dd): ");
        LocalDate date = LocalDate.parse(scanner.nextLine());
        System.out.print("Distance km: ");
        double distance = Double.parseDouble(scanner.nextLine());
        System.out.print("Duration minutes: ");
        int duration = Integer.parseInt(scanner.nextLine());
        TrainingLog log = TrainingLogService.getInstance().createLog(runner, date, distance, duration);
        System.out.println(log.toDisplayString());
    }

    private void editTrainingLog() {
        System.out.print("Log id: ");
        int logId = Integer.parseInt(scanner.nextLine());
        System.out.print("New date (yyyy-MM-dd or blank): ");
        String dateInput = scanner.nextLine();
        System.out.print("New distance km (0 to skip): ");
        double distance = Double.parseDouble(scanner.nextLine());
        System.out.print("New duration minutes (0 to skip): ");
        int duration = Integer.parseInt(scanner.nextLine());
        TrainingLog log = TrainingLogService.getInstance().editLog(logId,
                dateInput.isBlank() ? null : LocalDate.parse(dateInput), distance, duration);
        System.out.println(log.toDisplayString());
    }

    private void createForumPost() {
        System.out.print("Post content: ");
        ForumPost post = ForumService.getInstance().submitPost(runner, scanner.nextLine());
        System.out.println(post.toDisplayString());
    }

    private void viewPastRaces() {
        System.out.println("Completed races:");
        RegistrationService.getInstance().getRegistrationsForUser(runner.getId()).forEach(registration -> {
            Race race = repository.RaceRepository.getInstance().findById(registration.getRaceId()).orElse(null);
            if (race != null && race.getStartDateTime().isBefore(java.time.LocalDateTime.now())) {
                System.out.println(race.toDisplayString());
            }
        });
        System.out.println("Personal best pace by race distance:");
        TrainingLogService.getInstance().getPersonalBestLines(runner.getId()).forEach(System.out::println);
    }
}