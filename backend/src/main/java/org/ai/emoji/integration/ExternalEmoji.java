package org.ai.emoji.integration;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class ExternalEmoji {
    String name;
    String category;
    String group;
    Set<String> htmlCode;
    Set<String> unicode;
}
