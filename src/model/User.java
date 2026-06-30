package model;

import java.time.LocalDateTime;

public abstract class User {
    private final int id;
    private String username;
    private String email;
    private String passwordHash;
    private String firstName;
    private String lastName;
    private int age;
    private final String role;
    private String accountStatus;
    private boolean emailVerified;
    private int marathonPoints;
    private final LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
    private int failedLoginAttempts;
    private LocalDateTime lockedUntil;
    private boolean riskFlagged;
    private String riskFlagReason;
    private LocalDateTime bannedUntil;

    protected User(int id, String username, String email, String passwordHash, String firstName, String lastName,
            int age, String role, String accountStatus) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        this.firstName = firstName;
        this.lastName = lastName;
        this.age = age;
        this.role = role;
        this.accountStatus = accountStatus;
        this.createdAt = LocalDateTime.now();
        this.modifiedAt = this.createdAt;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
        touch();
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
        touch();
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
        touch();
    }

    public String getRole() {
        return role;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
        touch();
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public void setEmailVerified(boolean emailVerified) {
        this.emailVerified = emailVerified;
        touch();
    }

    public int getMarathonPoints() {
        return marathonPoints;
    }

    public void setMarathonPoints(int marathonPoints) {
        this.marathonPoints = marathonPoints;
        touch();
    }

    public void addMarathonPoints(int points) {
        this.marathonPoints += points;
        touch();
    }

    public void deductMarathonPoints(int points) {
        this.marathonPoints -= points;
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

    public int getFailedLoginAttempts() {
        return failedLoginAttempts;
    }

    public void setFailedLoginAttempts(int failedLoginAttempts) {
        this.failedLoginAttempts = failedLoginAttempts;
    }

    public LocalDateTime getLockedUntil() {
        return lockedUntil;
    }

    public void setLockedUntil(LocalDateTime lockedUntil) {
        this.lockedUntil = lockedUntil;
        touch();
    }

    public boolean isRiskFlagged() {
        return riskFlagged;
    }

    public void setRiskFlagged(boolean riskFlagged) {
        this.riskFlagged = riskFlagged;
        touch();
    }

    public String getRiskFlagReason() {
        return riskFlagReason;
    }

    public void setRiskFlagReason(String riskFlagReason) {
        this.riskFlagReason = riskFlagReason;
        touch();
    }

    public LocalDateTime getBannedUntil() {
        return bannedUntil;
    }

    public void setBannedUntil(LocalDateTime bannedUntil) {
        this.bannedUntil = bannedUntil;
        touch();
    }

    public boolean isCurrentlyBanned() {
        return bannedUntil != null && bannedUntil.isAfter(LocalDateTime.now());
    }

    public String toProfileString() {
        StringBuilder builder = new StringBuilder();
        builder.append("ID: ").append(id).append(System.lineSeparator());
        builder.append("Username: ").append(username).append(System.lineSeparator());
        builder.append("Email: ").append(email).append(System.lineSeparator());
        builder.append("Role: ").append(role).append(System.lineSeparator());
        builder.append("Status: ").append(accountStatus).append(System.lineSeparator());
        builder.append("Account Created at: ").append(util.DateUtil.format(createdAt)).append(System.lineSeparator());
        builder.append("Last Modified: ").append(util.DateUtil.format(modifiedAt)).append(System.lineSeparator());
        builder.append("Marathon Points: ").append(marathonPoints).append(System.lineSeparator());
        builder.append("Email Verified: ").append(emailVerified).append(System.lineSeparator());
        if (riskFlagged) {
            builder.append("Risk Flag: ").append(riskFlagReason == null ? "yes" : riskFlagReason)
                    .append(System.lineSeparator());
        }
        return builder.toString();
    }
}