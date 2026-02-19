package com.example.github_repo_reader.controller;

import com.example.github_repo_reader.model.dto.ApiResponse;
import com.example.github_repo_reader.model.dto.IndexDto;
import com.example.github_repo_reader.service.IndexService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class IndexController {

    private final IndexService indexService;

    @GetMapping("/read_indices")
    public ResponseEntity<ApiResponse<List<IndexDto>>> readIndices() {
        List<IndexDto> indices = indexService.getAllIndices();
        return ResponseEntity.ok(ApiResponse.success(indices));
    }

    @GetMapping("/read_indices/orders")
    public ResponseEntity<ApiResponse<List<String>>> readIndexOrders() {
        List<String> orders = indexService.getTopicOrders();
        return ResponseEntity.ok(ApiResponse.success(orders));
    }
}