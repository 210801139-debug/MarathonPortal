package model;

public class Admin extends User {
    public Admin(int id, String username, String email, String passwordHash, String firstName, String lastName, int age,
            String accountStatus) {
        super(id, username, email, passwordHash, firstName, lastName, age, "ADMIN", accountStatus);
    }
}