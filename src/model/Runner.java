package model;

public class Runner extends User {
    public Runner(int id, String username, String email, String passwordHash, String firstName, String lastName,
            int age, String accountStatus) {
        super(id, username, email, passwordHash, firstName, lastName, age, "RUNNER", accountStatus);
    }
}