package model;

import java.time.LocalDateTime;

public class Registration {
    private final int id;
    private final int userId;
    private final int raceId;
    private final LocalDateTime registeredAt;
    private String status;
    private int pointsCharged;

    public Registration(int id, int userId, int raceId, String status) {
        this.id = id;
        this.userId = userId;
        this.raceId = raceId;
        this.status = status;
        this.registeredAt = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public int getRaceId() {
        return raceId;
    }

    public LocalDateTime getRegisteredAt() {
        return registeredAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getPointsCharged() {
        return pointsCharged;
    }

    public void setPointsCharged(int pointsCharged) {
        this.pointsCharged = pointsCharged;
    }
}