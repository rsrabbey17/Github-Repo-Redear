package com.example.github_repo_reader.service;

import com.example.github_repo_reader.client.GitHubApiClient;
import com.example.github_repo_reader.config.GitHubConfig;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class GitHubService {

    private final GitHubApiClient gitHubApiClient;
    private final GitHubConfig gitHubConfig;

    public List<JsonNode> fetchContributors() {
        log.info("Fetching contributors for {}/{}",
                gitHubConfig.getRepository().getOwner(),
                gitHubConfig.getRepository().getName());
        return gitHubApiClient.getContributors();
    }

    public String fetchReadmeContent(String topic, String subTopic) {
        String path = buildPath(topic, subTopic);
        log.info("Fetching README content from path: {}", path);
        return gitHubApiClient.getReadmeContent(path);
    }

    public List<String> fetchAllTopics() {
        List<String> topics = new ArrayList<>();
        try {
            JsonNode content = gitHubApiClient.getRepositoryContent("");
            if (content != null && content.isArray()) {
                content.forEach(node -> {
                    if (node.has("type") && "dir".equals(node.get("type").asText())) {
                        topics.add(node.get("name").asText());
                    }
                });
            }
        } catch (Exception e) {
            log.error("Error fetching topics: {}", e.getMessage());
        }
        return topics;
    }

    public boolean hasReadme(String topic, String subTopic) {
        String path = buildPath(topic, subTopic);
        try {
            gitHubApiClient.getRepositoryContent(path + "/README.md");
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private String buildPath(String topic, String subTopic) {
        if (subTopic != null && !subTopic.isEmpty()) {
            return topic + "/" + subTopic;
        }
        return topic;
    }
}