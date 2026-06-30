package repository;

import database.DataStore;
import model.ForumPost;

import java.util.List;
import java.util.Optional;

public final class ForumRepository {
    private static final ForumRepository INSTANCE = new ForumRepository();
    private final DataStore store = DataStore.getInstance();

    private ForumRepository() {
    }

    public static ForumRepository getInstance() {
        return INSTANCE;
    }

    public ForumPost save(ForumPost post) {
        store.getForumPosts().removeIf(existing -> existing.getId() == post.getId());
        store.getForumPosts().add(post);
        return post;
    }

    public Optional<ForumPost> findById(int id) {
        return store.getForumPosts().stream().filter(post -> post.getId() == id).findFirst();
    }

    public List<ForumPost> findAll() {
        return store.getForumPosts();
    }

    public List<ForumPost> findPending() {
        return store.getForumPosts().stream().filter(post -> !post.isApproved() && !post.isDeleted()).toList();
    }
}