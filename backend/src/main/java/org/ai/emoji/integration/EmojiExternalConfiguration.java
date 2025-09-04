package org.ai.emoji.integration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

@Configuration
class EmojiExternalConfiguration {
    @Value("${app.integration.emoji.host}")
    String host;

    public String getCategoryPath() {
        return host + "/api/groups";
    }

    public String getGroupPath() {
        return host + "/api/groups";
    }

    public String getEmojisByCategory(String category) {
        return host + "/api/all/category/" + category;
    }

    public String getEmojisByGroup(String group) {
        return host + "/api/all/group/" + group;
    }

    public String getSearchEmojis(String query) {
        return host + "/api/search?q=" + query;
    }
}
