package com.example.github_repo_reader.controller;

import com.example.github_repo_reader.model.dto.ApiResponse;
import com.example.github_repo_reader.model.dto.BlogDto;
import com.example.github_repo_reader.service.BlogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class BlogController {

    private final BlogService blogService;

    @GetMapping("/read_blog")
    public ResponseEntity<ApiResponse<BlogDto>> readBlog(
            @RequestParam("topic_name") String topicName,
            @RequestParam(value = "sub_topic_name", required = false) String subTopicName) {

        BlogDto blogContent = blogService.getBlogContent(topicName, subTopicName);

        if (blogContent != null) {
            return ResponseEntity.ok(ApiResponse.success(blogContent));
        }

        // Try to sync if not found
        blogContent = blogService.syncBlogContent(topicName, subTopicName);

        if (blogContent != null) {
            return ResponseEntity.ok(ApiResponse.success(blogContent, "Content synced from GitHub"));
        }

        return ResponseEntity.notFound().build();
    }

    @PostMapping("/read_blog/sync")
    public ResponseEntity<ApiResponse<String>> syncBlog(
            @RequestParam("topic_name") String topicName,
            @RequestParam(value = "sub_topic_name", required = false) String subTopicName) {

        blogService.syncBlogContent(topicName, subTopicName);
        return ResponseEntity.ok(ApiResponse.success("Sync initiated", "Content sync started"));
    }
}