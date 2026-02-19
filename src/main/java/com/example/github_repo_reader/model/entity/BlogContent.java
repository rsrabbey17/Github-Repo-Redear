package com.example.github_repo_reader.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "blog_contents", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"topic_name", "sub_topic_name"})
})
@Data
@EntityListeners(AuditingEntityListener.class)
public class BlogContent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "topic_name", nullable = false)
    private String topicName;

    @Column(name = "sub_topic_name")
    private String subTopicName;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(columnDefinition = "TEXT")
    private String markdownContent;

    private String title;

    @Column(length = 500)
    private String excerpt;

    @Column(nullable = false)
    private Integer version = 1;

    @Column(nullable = false)
    private LocalDateTime contentLastUpdated;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    private String commitSha;

    @Column(nullable = false)
    private Boolean isActive = true;
}