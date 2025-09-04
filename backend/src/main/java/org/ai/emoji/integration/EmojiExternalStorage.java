package org.ai.emoji.integration;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.ClientHttpResponse;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.io.IOException;
import java.util.List;

@Slf4j
@Service
public class EmojiExternalStorage {

    RestTemplate httpClient = new RestTemplate();

    @Autowired
    EmojiExternalConfiguration emojiExternalConfiguration;

    @Autowired
    ObjectMapper objectMapper;

    public List<String> getCategories() {
        return executeRequest(emojiExternalConfiguration.getCategoryPath(), HttpMethod.GET, new TypeReference<>() {});
    }

    public List<String> getGroups() {
        return executeRequest(emojiExternalConfiguration.getGroupPath(), HttpMethod.GET, new TypeReference<>() {});

    }

    public List<ExternalEmoji> getEmojisByGroup(String group) {
        return executeRequest(emojiExternalConfiguration.getEmojisByGroup(group), HttpMethod.GET, new TypeReference<>() {});
    }

    public List<ExternalEmoji> getEmojisByCategory(String category) {
        return executeRequest(emojiExternalConfiguration.getEmojisByCategory(category), HttpMethod.GET, new TypeReference<>() {});

    }
    public List<ExternalEmoji> searchEmojis(String query) {
        return executeRequest(emojiExternalConfiguration.getSearchEmojis(query), HttpMethod.GET, new TypeReference<>() {});

    }

    public <T> T executeRequest(String uri, HttpMethod method, TypeReference<T> endType) {
        try {
            return httpClient.execute(uri, method, null, response -> this.handleResponse(response, endType));
        } catch (Exception e) {
            log.error("Request to external Emoji service failed with ", e);
            throw new RuntimeException();
        }
    }

    public <T> T handleResponse(ClientHttpResponse response, TypeReference<T> endType) {
        try {
            if (response.getStatusCode().is2xxSuccessful()) {
                try {
                    return objectMapper.readValue(response.getBody(), endType);
                } catch (IOException e) {
                    log.error("The Emoji response body can't be transformed to {}. Exception: ", endType, e);
                    throw new RuntimeException();
                }
            }

            log.error("The emoji external server returns {} response. Body {}", response.getStatusCode(), response.getBody());
            throw new RuntimeException();
        } catch (Exception e) {
            log.error("Failing reading emoji external response ", e);
            throw new RuntimeException();
        }
    }
}
