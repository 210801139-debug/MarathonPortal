package menu;

import exception.AuthenticationException;
import exception.RaceFullException;
import exception.UserNotFoundException;
import exception.ValidationException;
import model.User;
import service.AuthenticationService;
import service.EmailService;
import service.RaceService;
import service.SchedulerService;
import service.UserService;
import util.ConsolePrinter;

import java.util.Scanner;

public class MainMenu {
    private final Scanner scanner = new Scanner(System.in);

    public void show() {
        while (true) {
            ConsolePrinter.printHeader("Marathon Runner Portal");
            System.out.println("1. Register");
            System.out.println("2. Verify Email");
            System.out.println("3. Login");
            System.out.println("4. List Open Races");
            System.out.println("5. Run Maintenance Jobs");
            System.out.println("0. Exit");
            System.out.print("Choose: ");
            String choice = scanner.nextLine();
            try {
                switch (choice) {
                    case "1" -> register();
                    case "2" -> verify();
                    case "3" -> login();
                    case "4" -> listRaces();
                    case "5" -> SchedulerService.getInstance().runMaintenanceJobs();
                    case "0" -> {
                        System.out.println("Goodbye.");
                        return;
                    }
                    default -> System.out.println("Invalid option");
                }
            } catch (UserNotFoundException | ValidationException | AuthenticationException | RaceFullException ex) {
                printException(ex);
            }
        }
    }

    private void register() {
        System.out.print("Role (RUNNER/ADMIN): ");
        String role = scanner.nextLine();
        System.out.print("Username: ");
        String username = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        System.out.print("First name: ");
        String firstName = scanner.nextLine();
        System.out.print("Last name: ");
        String lastName = scanner.nextLine();
        System.out.print("Age: ");
        int age = Integer.parseInt(scanner.nextLine());
        User user = UserService.getInstance().registerUser(role, username, email, password, firstName, lastName, age);
        EmailService.getInstance().sendVerificationEmail(user);
        System.out.println("Account created. Status: " + user.getAccountStatus());
    }

    private void verify() {
        System.out.print("Email: ");
        User user = UserService.getInstance().verifyEmail(scanner.nextLine());
        System.out.println("Verified user: " + user.getUsername());
    }

    private void login() {
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Password: ");
        String password = scanner.nextLine();
        User user = AuthenticationService.getInstance().login(email, password);
        if ("ADMIN".equalsIgnoreCase(user.getRole())) {
            new AdminMenu(scanner, user).show();
        } else {
            new RunnerMenu(scanner, user).show();
        }
    }

    private void listRaces() {
        RaceService.getInstance().listOpenRaces("", "")
                .forEach(race -> System.out.println(race.toDisplayString()));
    }

    private void printException(RuntimeException ex) {
        int status = 500;
        if (ex instanceof ValidationException validationException) {
            status = validationException.getStatusCode();
        } else if (ex instanceof AuthenticationException authenticationException) {
            status = authenticationException.getStatusCode();
        } else if (ex instanceof UserNotFoundException notFoundException) {
            status = notFoundException.getStatusCode();
        } else if (ex instanceof RaceFullException raceFullException) {
            status = raceFullException.getStatusCode();
        }
        System.out.println("Error [HTTP " + status + "]: " + ex.getMessage());
    }
}