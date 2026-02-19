package com.example.github_repo_reader.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContributorDto {
    private String username;
    private String avatarUrl;
    private String profileUrl;
    private Integer contributions;
    private Integer contributionsCount;
}