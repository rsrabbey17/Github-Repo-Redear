package com.example.github_repo_reader.repository;

import com.example.github_repo_reader.model.entity.BlogContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BlogContentRepository extends JpaRepository<BlogContent, Long> {

    Optional<BlogContent> findByTopicNameAndSubTopicName(String topicName, String subTopicName);

    List<BlogContent> findByTopicName(String topicName);

    @Query("SELECT b FROM BlogContent b WHERE b.contentLastUpdated < :cutoffTime")
    List<BlogContent> findStaleContent(LocalDateTime cutoffTime);

    @Query("SELECT b FROM BlogContent b WHERE b.isActive = true")
    List<BlogContent> findAllActive();

    @Modifying
    @Query("UPDATE BlogContent b SET b.isActive = false WHERE b.contentLastUpdated < :cutoffTime")
    int deactivateStaleContent(LocalDateTime cutoffTime);

    boolean existsByTopicNameAndSubTopicName(String topicName, String subTopicName);
}