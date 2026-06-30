package validation;

import exception.ValidationException;

import java.util.Arrays;
import java.util.List;

public final class ForumValidator {
    private static final List<String> BANNED_WORDS = Arrays.asList("spam", "scam", "abuse");

    private ForumValidator() {
    }

    public static boolean containsBannedWord(String content) {
        String lower = content == null ? "" : content.toLowerCase();
        return BANNED_WORDS.stream().anyMatch(lower::contains);
    }

    public static boolean containsLink(String content) {
        String lower = content == null ? "" : content.toLowerCase();
        return lower.contains("http://") || lower.contains("https://") || lower.contains("www.");
    }

    public static void validateContent(String content) {
        if (content == null || content.isBlank()) {
            throw new ValidationException("Forum post content is required");
        }
    }
}