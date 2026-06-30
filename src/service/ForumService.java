package service;

import exception.ValidationException;
import model.ForumPost;
import model.User;
import repository.ForumRepository;
import validation.ForumValidator;

import java.time.LocalDateTime;
import java.util.List;

public final class ForumService {
    private static final ForumService INSTANCE = new ForumService();
    private final ForumRepository forumRepository = ForumRepository.getInstance();

    private ForumService() {
    }

    public static ForumService getInstance() {
        return INSTANCE;
    }

    public ForumPost submitPost(User user, String content) {
        ForumValidator.validateContent(content);
        if (user.isCurrentlyBanned()) {
            throw new ValidationException("User is temporarily banned until " + user.getBannedUntil());
        }
        ForumPost post = new ForumPost(database.DataStore.getInstance().nextForumPostId(), user.getId(), content);
        boolean bannedWord = ForumValidator.containsBannedWord(content);
        boolean hasLink = ForumValidator.containsLink(content);
        if (bannedWord) {
            post.setFlagged(true);
            post.setFlaggedReason("Contains banned words");
        }
        if (hasLink) {
            post.setManualApprovalRequired(true);
        }
        if (bannedWord || hasLink) {
            user.setRiskFlagged(true);
            user.setRiskFlagReason("Forum moderation required");
        }
        if (countFlaggedPosts(user.getId()) >= 3) {
            user.setBannedUntil(LocalDateTime.now().plusDays(util.Constants.TEMP_BAN_DAYS));
        }
        forumRepository.save(post);
        audit("SUBMIT_POST", "User " + user.getEmail() + " submitted post " + post.getId());
        return post;
    }

    public ForumPost approvePost(int postId) {
        ForumPost post = forumRepository.findById(postId)
                .orElseThrow(() -> new ValidationException("Post not found", 404));
        post.setApproved(true);
        post.setManualApprovalRequired(false);
        forumRepository.save(post);
        audit("APPROVE_POST", "Approved post " + postId);
        return post;
    }

    public void autoDeleteOldPosts() {
        forumRepository.findAll().stream()
                .filter(post -> post.getCreatedAt().isBefore(LocalDateTime.now().minusYears(1)))
                .forEach(post -> post.setDeleted(true));
        audit("CLEANUP_POSTS", "Auto-deleted forum posts older than 1 year");
    }

    public long countFlaggedPosts(int userId) {
        return forumRepository.findAll().stream().filter(post -> post.getUserId() == userId && post.isFlagged())
                .count();
    }

    public List<ForumPost> getPendingPosts() {
        return forumRepository.findPending();
    }

    public List<ForumPost> getAllPosts() {
        return forumRepository.findAll();
    }

    private void audit(String action, String details) {
        String log = LocalDateTime.now() + " | " + action + " | " + details;
        database.DataStore.getInstance().addAuditLog(log);
        util.FileUtil.appendLine("data/auditlogs.txt", log);
    }
}