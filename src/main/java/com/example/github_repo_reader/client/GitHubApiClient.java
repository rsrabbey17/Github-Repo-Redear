package com.example.github_repo_reader.client;

import com.example.github_repo_reader.config.GitHubConfig;
import com.example.github_repo_reader.exception.GitHubApiException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;

@Component
@RequiredArgsConstructor
@Slf4j
public class GitHubApiClient {

    private final GitHubConfig gitHubConfig;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(List.of(MediaType.APPLICATION_JSON));
        headers.setBearerAuth(gitHubConfig.getToken());
        headers.set("User-Agent", "SpringBoot-GitHub-Reader");
        return headers;
    }

    public List<JsonNode> getContributors() {
        String url = UriComponentsBuilder
                .fromHttpUrl(gitHubConfig.getApi().getBaseUrl())
                .path("/repos/{owner}/{name}/contributors")
                .queryParam("per_page", 100)
                .buildAndExpand(gitHubConfig.getRepository().getOwner(),
                        gitHubConfig.getRepository().getName())
                .toUriString();

        return fetchPaginatedResults(url);
    }

    public JsonNode getRepositoryContent(String path) {
        String url = UriComponentsBuilder
                .fromHttpUrl(gitHubConfig.getApi().getBaseUrl())
                .path("/repos/{owner}/{name}/contents/{path}")
                .buildAndExpand(gitHubConfig.getRepository().getOwner(),
                        gitHubConfig.getRepository().getName(),
                        path)
                .toUriString();

        return fetchContent(url);
    }

    public String getReadmeContent(String path) {
        try {
            JsonNode content = getRepositoryContent(path + "/README.md");
            if (content != null && content.has("content")) {
                String base64Content = content.get("content").asText();
                return new String(Base64.getDecoder().decode(base64Content.replace("\n", "")));
            }
            return null;
        } catch (Exception e) {
            log.warn("README not found at path: {}", path);
            return null;
        }
    }

    public JsonNode getCommit(String sha) {
        String url = UriComponentsBuilder
                .fromHttpUrl(gitHubConfig.getApi().getBaseUrl())
                .path("/repos/{owner}/{name}/commits/{sha}")
                .buildAndExpand(gitHubConfig.getRepository().getOwner(),
                        gitHubConfig.getRepository().getName(),
                        sha)
                .toUriString();

        return fetchContent(url);
    }

    private List<JsonNode> fetchPaginatedResults(String url) {
        List<JsonNode> allResults = new ArrayList<>();
        String nextUrl = url;

        while (nextUrl != null) {
            try {
                HttpEntity<Void> entity = new HttpEntity<>(createHeaders());
                ResponseEntity<JsonNode> response = restTemplate.exchange(
                        nextUrl,
                        HttpMethod.GET,
                        entity,
                        JsonNode.class
                );

                if (response.getBody() != null && response.getBody().isArray()) {
                    response.getBody().forEach(allResults::add);
                }

                nextUrl = getNextPageUrl(response.getHeaders());

            } catch (HttpClientErrorException e) {
                log.error("GitHub API error: {}", e.getMessage());
                throw new GitHubApiException("Failed to fetch from GitHub: " + e.getMessage());
            }
        }

        return allResults;
    }

    private JsonNode fetchContent(String url) {
        try {
            HttpEntity<Void> entity = new HttpEntity<>(createHeaders());
            ResponseEntity<JsonNode> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    JsonNode.class
            );
            return response.getBody();
        } catch (HttpClientErrorException e) {
            log.error("GitHub API error: {}", e.getMessage());
            throw new GitHubApiException("Failed to fetch from GitHub: " + e.getMessage());
        }
    }

    private String getNextPageUrl(HttpHeaders headers) {
        List<String> links = headers.get("Link");
        if (links != null && !links.isEmpty()) {
            for (String link : links) {
                String[] parts = link.split(",");
                for (String part : parts) {
                    if (part.contains("rel=\"next\"")) {
                        int start = part.indexOf('<') + 1;
                        int end = part.indexOf('>');
                        return part.substring(start, end);
                    }
                }
            }
        }
        return null;
    }
}