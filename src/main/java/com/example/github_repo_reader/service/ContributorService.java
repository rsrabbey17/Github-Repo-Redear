package com.example.github_repo_reader.service;

import com.example.github_repo_reader.model.dto.ContributorDto;
import com.example.github_repo_reader.model.entity.Contributor;
import com.example.github_repo_reader.repository.ContributorRepository;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ContributorService {

    private final ContributorRepository contributorRepository;
    private final GitHubService gitHubService;

    @Transactional
    public void syncContributors() {
        log.info("Starting contributor sync...");

        try {
            List<JsonNode> contributors = gitHubService.fetchContributors();
            LocalDateTime syncTime = LocalDateTime.now();

            for (JsonNode contributor : contributors) {
                String username = contributor.get("login").asText();
                int contributions = contributor.get("contributions").asInt();
                String avatarUrl = contributor.get("avatar_url").asText();
                String profileUrl = contributor.get("html_url").asText();

                Contributor existing = contributorRepository.findByUsername(username)
                        .orElse(new Contributor());

                existing.setUsername(username);
                existing.setAvatarUrl(avatarUrl);
                existing.setProfileUrl(profileUrl);
                existing.setContributions(contributions);
                existing.setContributionsCount(contributions);
                existing.setLastSyncedAt(syncTime);

                contributorRepository.save(existing);
            }

            // Remove stale contributors
            LocalDateTime cutoffTime = syncTime.minusDays(1);
            contributorRepository.deleteByLastSyncedAtBefore(cutoffTime);

            log.info("Contributor sync completed. Total: {}", contributors.size());

        } catch (Exception e) {
            log.error("Failed to sync contributors: {}", e.getMessage());
            throw new RuntimeException("Contributor sync failed", e);
        }
    }

    public List<ContributorDto> getAllContributors() {
        return contributorRepository.findTopContributors(PageRequest.of(0, 100))
                .stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public ContributorDto getContributor(String username) {
        return contributorRepository.findByUsername(username)
                .map(this::convertToDto)
                .orElse(null);
    }

    public Long getTotalContributions() {
        return contributorRepository.getTotalContributions();
    }

    private ContributorDto convertToDto(Contributor contributor) {
        return ContributorDto.builder()
                .username(contributor.getUsername())
                .avatarUrl(contributor.getAvatarUrl())
                .profileUrl(contributor.getProfileUrl())
                .contributions(contributor.getContributions())
                .contributionsCount(contributor.getContributionsCount())
                .build();
    }
}