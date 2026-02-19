package com.example.github_repo_reader.repository;

import com.example.github_repo_reader.model.entity.Contributor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ContributorRepository extends JpaRepository<Contributor, Long> {

    Optional<Contributor> findByUsername(String username);

    List<Contributor> findByContributionsGreaterThan(Integer minContributions);

    @Query("SELECT c FROM Contributor c ORDER BY c.contributions DESC")
    List<Contributor> findTopContributors(Pageable pageable);

    @Query("SELECT COUNT(c) FROM Contributor c WHERE c.lastSyncedAt < :cutoffTime")
    long countStaleContributors(LocalDateTime cutoffTime);

    @Query("SELECT SUM(c.contributions) FROM Contributor c")
    Long getTotalContributions();

    void deleteByLastSyncedAtBefore(LocalDateTime cutoffTime);
}