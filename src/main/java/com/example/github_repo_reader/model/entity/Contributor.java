package com.example.github_repo_reader.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "contributors", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"username"})
})
@Data
@EntityListeners(AuditingEntityListener.class)
public class Contributor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    private String avatarUrl;

    private String profileUrl;

    @Column(nullable = false)
    private Integer contributions;

    @Column(nullable = false)
    private Integer contributionsCount;

    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;

    @Column(nullable = false)
    private LocalDateTime lastSyncedAt;
}