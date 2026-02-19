package com.example.github_repo_reader.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BlogDto {
    private String topicName;
    private String subTopicName;
    private String title;
    private String content;
    private String markdownContent;
    private String excerpt;
    private LocalDateTime lastUpdated;
    private Integer version;
    private String commitSha;
}