package repository;

import database.DataStore;
import model.User;

import java.util.List;
import java.util.Optional;

public final class UserRepository {
    private static final UserRepository INSTANCE = new UserRepository();

    private final DataStore store = DataStore.getInstance();

    private UserRepository() {
    }

    public static UserRepository getInstance() {
        return INSTANCE;
    }

    public User save(User user) {
        store.getUsers().removeIf(existing -> existing.getId() == user.getId());
        store.getUsers().add(user);
        return user;
    }

    public Optional<User> findById(int id) {
        return store.getUsers().stream().filter(user -> user.getId() == id).findFirst();
    }

    public Optional<User> findByEmail(String email) {
        return store.getUsers().stream().filter(user -> user.getEmail().equalsIgnoreCase(email)).findFirst();
    }

    public List<User> findAll() {
        return store.getUsers();
    }
}