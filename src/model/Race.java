package model;

import java.time.LocalDateTime;

public class Race {
    private final int id;
    private String name;
    private LocalDateTime startDateTime;
    private String location;
    private String distance;
    private boolean registrationOpen;
    private boolean active;
    private int capacity;
    private int registeredCount;
    private final LocalDateTime createdAt;
    private LocalDateTime lastModifiedAt;
    private boolean cancelled;
    private String cancellationReason;

    public Race(int id, String name, LocalDateTime startDateTime, String location, String distance,
            boolean registrationOpen, boolean active, int capacity) {
        this.id = id;
        this.name = name;
        this.startDateTime = startDateTime;
        this.location = location;
        this.distance = distance;
        this.registrationOpen = registrationOpen;
        this.active = active;
        this.capacity = capacity;
        this.createdAt = LocalDateTime.now();
        this.lastModifiedAt = this.createdAt;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
        touch();
    }

    public LocalDateTime getStartDateTime() {
        return startDateTime;
    }

    public void setStartDateTime(LocalDateTime startDateTime) {
        this.startDateTime = startDateTime;
        touch();
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
        touch();
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
        touch();
    }

    public boolean isRegistrationOpen() {
        return registrationOpen;
    }

    public void setRegistrationOpen(boolean registrationOpen) {
        this.registrationOpen = registrationOpen;
        touch();
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
        touch();
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
        touch();
    }

    public int getRegisteredCount() {
        return registeredCount;
    }

    public void setRegisteredCount(int registeredCount) {
        this.registeredCount = registeredCount;
        touch();
    }

    public void incrementRegisteredCount() {
        this.registeredCount++;
        touch();
    }

    public void decrementRegisteredCount() {
        if (this.registeredCount > 0) {
            this.registeredCount--;
            touch();
        }
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getLastModifiedAt() {
        return lastModifiedAt;
    }

    public void touch() {
        this.lastModifiedAt = LocalDateTime.now();
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
        touch();
    }

    public String getCancellationReason() {
        return cancellationReason;
    }

    public void setCancellationReason(String cancellationReason) {
        this.cancellationReason = cancellationReason;
        touch();
    }

    public String toDisplayString() {
        return "Race #" + id + " | " + name + " | " + distance + " | " + location + " | Start: "
                + util.DateUtil.format(startDateTime) + " | Open: " + registrationOpen + " | Active: " + active
                + " | Registrations: " + registeredCount + "/" + capacity
                + (cancelled ? " | Cancelled: " + cancellationReason : "")
                + (lastModifiedAt != null ? " | Last Modified: " + util.DateUtil.format(lastModifiedAt) : "");
    }
}