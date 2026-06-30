package database;

import model.ForumPost;
import model.Race;
import model.Registration;
import model.TrainingLog;
import model.User;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class DataStore {
    private static final DataStore INSTANCE = new DataStore();

    private final List<User> users = new ArrayList<>();
    private final List<Race> races = new ArrayList<>();
    private final List<Registration> registrations = new ArrayList<>();
    private final List<TrainingLog> trainingLogs = new ArrayList<>();
    private final List<ForumPost> forumPosts = new ArrayList<>();
    private final List<String> auditLogs = new ArrayList<>();

    private int userSequence = 1;
    private int raceSequence = 1;
    private int registrationSequence = 1;
    private int trainingLogSequence = 1;
    private int forumPostSequence = 1;

    private DataStore() {
    }

    public static DataStore getInstance() {
        return INSTANCE;
    }

    public List<User> getUsers() {
        return users;
    }

    public List<Race> getRaces() {
        return races;
    }

    public List<Registration> getRegistrations() {
        return registrations;
    }

    public List<TrainingLog> getTrainingLogs() {
        return trainingLogs;
    }

    public List<ForumPost> getForumPosts() {
        return forumPosts;
    }

    public List<String> getAuditLogs() {
        return auditLogs;
    }

    public int nextUserId() {
        return userSequence++;
    }

    public int nextRaceId() {
        return raceSequence++;
    }

    public int nextRegistrationId() {
        return registrationSequence++;
    }

    public int nextTrainingLogId() {
        return trainingLogSequence++;
    }

    public int nextForumPostId() {
        return forumPostSequence++;
    }

    public void addAuditLog(String log) {
        auditLogs.add(log);
    }

    public List<User> snapshotUsers() {
        return Collections.unmodifiableList(users);
    }
}