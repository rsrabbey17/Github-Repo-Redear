package com.example.github_repo_reader.controller;

import com.example.github_repo_reader.model.dto.ApiResponse;
import com.example.github_repo_reader.model.dto.ContributorDto;
import com.example.github_repo_reader.service.ContributorService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ContributorController {

    private final ContributorService contributorService;

    @GetMapping("/read_contributions")
    public ResponseEntity<ApiResponse<List<ContributorDto>>> readContributions() {
        List<ContributorDto> contributors = contributorService.getAllContributors();
        return ResponseEntity.ok(ApiResponse.success(contributors));
    }

    @GetMapping("/read_contributions/{username}")
    public ResponseEntity<ApiResponse<ContributorDto>> readContribution(@PathVariable String username) {
        ContributorDto contributor = contributorService.getContributor(username);
        if (contributor != null) {
            return ResponseEntity.ok(ApiResponse.success(contributor));
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/read_contributions/stats/total")
    public ResponseEntity<ApiResponse<Long>> getTotalContributions() {
        Long total = contributorService.getTotalContributions();
        return ResponseEntity.ok(ApiResponse.success(total));
    }

    // ✨ NEW: Add this POST endpoint for manual sync
    @PostMapping("/read_contributions/sync")
    public ResponseEntity<ApiResponse<String>> syncContributions() {
        contributorService.syncContributors();
        return ResponseEntity.ok(ApiResponse.success("Contributors sync triggered successfully"));
    }
}