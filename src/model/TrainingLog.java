package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class TrainingLog {
    private final int id;
    private final int userId;
    private LocalDate logDate;
    private double distanceKm;
    private int durationMinutes;
    private final LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
    private boolean flagged;
    private String flagReason;

    public TrainingLog(int id, int userId, LocalDate logDate, double distanceKm, int durationMinutes) {
        this.id = id;
        this.userId = userId;
        this.logDate = logDate;
        this.distanceKm = distanceKm;
        this.durationMinutes = durationMinutes;
        this.createdAt = LocalDateTime.now();
        this.modifiedAt = this.createdAt;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public LocalDate getLogDate() {
        return logDate;
    }

    public void setLogDate(LocalDate logDate) {
        this.logDate = logDate;
        touch();
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
        touch();
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
        touch();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getModifiedAt() {
        return modifiedAt;
    }

    public void touch() {
        this.modifiedAt = LocalDateTime.now();
    }

    public boolean isFlagged() {
        return flagged;
    }

    public void setFlagged(boolean flagged) {
        this.flagged = flagged;
        touch();
    }

    public String getFlagReason() {
        return flagReason;
    }

    public void setFlagReason(String flagReason) {
        this.flagReason = flagReason;
        touch();
    }

    public String toDisplayString() {
        String edited = modifiedAt != null && !modifiedAt.equals(createdAt) ? " | Edited" : "";
        return "Log #" + id + " | Date: " + logDate + " | Distance: " + distanceKm + " km | Duration: "
                + durationMinutes + " min | Logged " + util.DateUtil.recency(createdAt) + edited
                + (flagged ? " | Flagged: " + flagReason : "");
    }
}