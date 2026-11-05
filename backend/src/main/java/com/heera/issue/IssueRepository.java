package com.heera.issue;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface IssueRepository extends JpaRepository<Issue, Long> {

    List<Issue> findAllByProjectIdOrderByIssueNumberAsc(Long projectId);

    Optional<Issue> findByIdAndProjectId(Long id, Long projectId);

    @Query("SELECT COALESCE(MAX(i.issueNumber), 0) FROM Issue i WHERE i.projectId = :projectId")
    Long findMaxIssueNumberByProjectId(@Param("projectId") Long projectId);

    @Modifying
    @Query("DELETE FROM Issue i WHERE i.projectId = :projectId")
    int deleteAllByProjectId(@Param("projectId") Long projectId);
}
