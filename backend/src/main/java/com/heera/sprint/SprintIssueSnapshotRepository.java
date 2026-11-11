
package com.heera.sprint;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SprintIssueSnapshotRepository
        extends JpaRepository<SprintIssueSnapshot, Long> {

    List<SprintIssueSnapshot> findAllBySprintIdAndSnapshotTypeOrderByIssueKeyAsc(
            Long sprintId,
            String snapshotType);

    long countBySprintIdAndSnapshotType(
            Long sprintId,
            String snapshotType);

    long countBySprintIdAndSnapshotTypeAndIssueStatus(
            Long sprintId,
            String snapshotType,
            String issueStatus);

    boolean existsBySprintIdAndIssueKeyAndSnapshotType(
            Long sprintId,
            String issueKey,
            String snapshotType);
}
