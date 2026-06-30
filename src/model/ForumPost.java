package model;

import java.time.LocalDateTime;

public class ForumPost {
    private final int id;
    private final int userId;
    private String content;
    private final LocalDateTime createdAt;
    private LocalDateTime modifiedAt;
    private boolean approved;
    private boolean flagged;
    private boolean manualApprovalRequired;
    private String flaggedReason;
    private boolean deleted;

    public ForumPost(int id, int userId, String content) {
        this.id = id;
        this.userId = userId;
        this.content = content;
        this.createdAt = LocalDateTime.now();
        this.modifiedAt = this.createdAt;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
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

    public boolean isApproved() {
        return approved;
    }

    public void setApproved(boolean approved) {
        this.approved = approved;
        touch();
    }

    public boolean isFlagged() {
        return flagged;
    }

    public void setFlagged(boolean flagged) {
        this.flagged = flagged;
        touch();
    }

    public boolean isManualApprovalRequired() {
        return manualApprovalRequired;
    }

    public void setManualApprovalRequired(boolean manualApprovalRequired) {
        this.manualApprovalRequired = manualApprovalRequired;
        touch();
    }

    public String getFlaggedReason() {
        return flaggedReason;
    }

    public void setFlaggedReason(String flaggedReason) {
        this.flaggedReason = flaggedReason;
        touch();
    }

    public boolean isDeleted() {
        return deleted;
    }

    public void setDeleted(boolean deleted) {
        this.deleted = deleted;
        touch();
    }

    public String toDisplayString() {
        return "Post #" + id + " | User: " + userId + " | Approved: " + approved + " | Flagged: " + flagged
                + " | Manual Approval: " + manualApprovalRequired + " | Deleted: " + deleted + " | Content: " + content;
    }
}