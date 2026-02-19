package com.example.github_repo_reader.repository;

import com.example.github_repo_reader.model.entity.TopicIndex;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TopicIndexRepository extends JpaRepository<TopicIndex, Long> {

    Optional<TopicIndex> findByTopicName(String topicName);

    List<TopicIndex> findByDisplayOrderGreaterThan(Integer order);

    @Query("SELECT t FROM TopicIndex t ORDER BY t.displayOrder ASC")
    List<TopicIndex> findAllOrdered();

    @Query("SELECT MAX(t.displayOrder) FROM TopicIndex t")
    Integer getMaxDisplayOrder();

    boolean existsByTopicName(String topicName);
}