package org.ai.emoji.service;

import org.ai.emoji.integration.EmojiExternalStorage;
import org.ai.emoji.storage.LikeStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@Service
public class EmojiService {
    @Autowired
    EmojiExternalStorage emojiExternalStorage;
    @Autowired(required = false)
    LikeStorage likeStorage;

    public List<String> getCategories() {
        return emojiExternalStorage.getCategories();
    }

    public List<String> getGroups() {
        return emojiExternalStorage.getGroups();
    }

    public List<Emoji> searchEmojis(String group, String category, String query, String mail, boolean liked) {
        if (query != null && !query.isEmpty()) {
            Set<String> likedHtmlCodes = liked ? likeStorage.likedHtmlCodes(mail) : Collections.emptySet();
            return emojiExternalStorage.searchEmojis(query).stream()
                    .filter(extEmoji -> category == null || category.isEmpty() || extEmoji.getCategory().equals(category))
                    .filter(extEmoji -> group == null || group.isEmpty() || extEmoji.getGroup().equals(group))
                    .filter(extEmoji -> !liked || likedHtmlCodes.stream().anyMatch(code -> extEmoji.getHtmlCode().contains(code)))
                    .map(Emoji::new)
                    .toList();
        }

        if (category != null && !category.isEmpty()) {
            Set<String> likedHtmlCodes = liked ? likeStorage.likedHtmlCodes(mail) : Collections.emptySet();
            return emojiExternalStorage.getEmojisByCategory(category).stream()
                    .filter(externalEmoji -> group == null || group.isEmpty() || externalEmoji.getGroup().equals(group))
                    .filter(extEmoji -> !liked || likedHtmlCodes.stream().anyMatch(code -> extEmoji.getHtmlCode().contains(code)))
                    .map(Emoji::new)
                    .toList();
        }

        if (group != null && !group.isEmpty()) {
            Set<String> likedHtmlCodes = liked ? likeStorage.likedHtmlCodes(mail) : Collections.emptySet();
            return emojiExternalStorage.getEmojisByGroup(group).stream()
                    .filter(extEmoji -> !liked || likedHtmlCodes.stream().anyMatch(code -> extEmoji.getHtmlCode().contains(code)))
                    .map(Emoji::new)
                    .toList();
        }

        return Collections.emptyList();
    }

    public void likeEmoji(String email, Set<String> htmlCodes, boolean like) {
        likeStorage.likeEmoji(email, htmlCodes, like);
    }
}
