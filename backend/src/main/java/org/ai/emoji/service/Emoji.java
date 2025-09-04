package org.ai.emoji.service;

import org.ai.emoji.integration.ExternalEmoji;

import java.util.Set;

public record Emoji(
        String name,
        String category,
        String group,
        Boolean liked,
        Set<String> htmlCodes,
        Set<String> uniCodes) {

    public Emoji(ExternalEmoji externalEmoji) {
        this(externalEmoji.getName(), externalEmoji.getCategory(), externalEmoji.getGroup(), false, externalEmoji.getHtmlCode(), externalEmoji.getUnicode());
    }

    public Emoji(ExternalEmoji externalEmoji, boolean liked) {
        this(externalEmoji.getName(), externalEmoji.getCategory(), externalEmoji.getGroup(), liked, externalEmoji.getHtmlCode(), externalEmoji.getUnicode());
    }
}
