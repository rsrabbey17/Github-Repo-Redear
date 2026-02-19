package com.example.github_repo_reader.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IndexDto {
    private String topicName;
    private String displayName;
    private Integer displayOrder;
    private String description;
    private List<String> subTopics;
}