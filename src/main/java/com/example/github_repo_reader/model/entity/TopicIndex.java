package com.example.github_repo_reader.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "topic_indices")
@Data
@EntityListeners(AuditingEntityListener.class)
public class TopicIndex {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String topicName;

    @Column(nullable = false)
    private String displayName;

    @Column(nullable = false)
    private Integer displayOrder;

    private String description;

    private String path;

    private Boolean hasSubTopics = false;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}