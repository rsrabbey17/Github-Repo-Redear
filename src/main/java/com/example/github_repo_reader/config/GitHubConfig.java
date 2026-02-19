package com.example.github_repo_reader.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "github")
@Data
public class GitHubConfig {
    private String token;
    private Repository repository = new Repository();
    private Api api = new Api();

    @Data
    public static class Repository {
        private String owner;
        private String name;
    }

    @Data
    public static class Api {
        private String baseUrl;
    }
}