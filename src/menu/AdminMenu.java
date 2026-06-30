package menu;

import model.ForumPost;
import model.Race;
import model.User;
import service.AnalyticsService;
import service.ExportService;
import service.ForumService;
import service.RaceService;
import service.SchedulerService;
import util.ConsolePrinter;

import java.time.LocalDateTime;
import java.util.Scanner;

public class AdminMenu {
    private final Scanner scanner;
    private final User admin;

    public AdminMenu(Scanner scanner, User admin) {
        this.scanner = scanner;
        this.admin = admin;
    }

    public void show() {
        while (true) {
            ConsolePrinter.printHeader("Admin Dashboard");
            System.out.println("1. View Analytics");
            System.out.println("2. Add Race");
            System.out.println("3. Edit Race");
            System.out.println("4. Deactivate Race");
            System.out.println("5. Review Forum Posts");
            System.out.println("6. Export Data");
            System.out.println("7. Run Maintenance Jobs");
            System.out.println("8. Cancel Race Due to Weather");
            System.out.println("0. Logout");
            System.out.print("Choose: ");
            switch (scanner.nextLine()) {
                case "1" ->
                    AnalyticsService.getInstance().buildDashboard().getSummaryLines().forEach(System.out::println);
                case "2" -> addRace();
                case "3" -> editRace();
                case "4" -> deactivateRace();
                case "5" -> reviewPosts();
                case "6" -> exportData();
                case "7" -> SchedulerService.getInstance().runMaintenanceJobs();
                case "8" -> cancelRace();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Invalid option");
            }
        }
    }

    private void addRace() {
        System.out.print("Name: ");
        String name = scanner.nextLine();
        System.out.print("Start date-time (yyyy-MM-ddTHH:mm): ");
        LocalDateTime start = LocalDateTime.parse(scanner.nextLine());
        System.out.print("Location: ");
        String location = scanner.nextLine();
        System.out.print("Distance (5K, 10K, Half, Full Marathon): ");
        String distance = scanner.nextLine();
        System.out.print("Capacity: ");
        int capacity = Integer.parseInt(scanner.nextLine());
        Race race = RaceService.getInstance().addRace(name, start, location, distance, capacity);
        System.out.println(race.toDisplayString());
    }

    private void editRace() {
        System.out.print("Race id: ");
        int raceId = Integer.parseInt(scanner.nextLine());
        System.out.print("New name: ");
        String name = scanner.nextLine();
        System.out.print("New start date-time (or blank): ");
        String start = scanner.nextLine();
        System.out.print("New location: ");
        String location = scanner.nextLine();
        System.out.print("New distance: ");
        String distance = scanner.nextLine();
        System.out.print("New capacity: ");
        int capacity = Integer.parseInt(scanner.nextLine());
        Race race = RaceService.getInstance().editRace(raceId, name,
                start.isBlank() ? null : LocalDateTime.parse(start), location, distance, capacity, true, true);
        System.out.println(race.toDisplayString());
    }

    private void deactivateRace() {
        System.out.print("Race id: ");
        RaceService.getInstance().deactivateRace(Integer.parseInt(scanner.nextLine()));
        System.out.println("Race deactivated");
    }

    private void reviewPosts() {
        for (ForumPost post : ForumService.getInstance().getPendingPosts()) {
            System.out.println(post.toDisplayString());
        }
        System.out.print("Approve post id (0 to skip): ");
        int postId = Integer.parseInt(scanner.nextLine());
        if (postId > 0) {
            System.out.println(ForumService.getInstance().approvePost(postId).toDisplayString());
        }
    }

    private void exportData() {
        ExportService.getInstance().exportAll(admin);
        ExportService.getInstance().exportAnalyticsPdf();
        System.out.println("Exports completed.");
    }

    private void cancelRace() {
        System.out.print("Race id: ");
        RaceService.getInstance().cancelForWeather(Integer.parseInt(scanner.nextLine()));
        System.out.println("Race cancelled and refund processed");
    }
}