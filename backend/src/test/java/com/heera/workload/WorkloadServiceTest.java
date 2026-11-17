package com.heera.workload;

import com.heera.issue.Issue;
import com.heera.issue.IssueRepository;
import com.heera.project.Project;
import com.heera.project.ProjectRepository;
import com.heera.sprint.Sprint;
import com.heera.sprint.SprintRepository;
import com.heera.user.User;
import com.heera.user.UserRepository;
import com.heera.workspace.WorkspaceMembership;
import com.heera.workspace.WorkspaceMembershipRepository;
import com.heera.workspace.WorkspaceRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WorkloadServiceTest {

    @Mock
    private WorkspaceRepository workspaceRepository;

    @Mock
    private WorkspaceMembershipRepository membershipRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private IssueRepository issueRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SprintRepository sprintRepository;

    @InjectMocks
    private WorkloadService workloadService;

    @Test
    void getOverviewReturnsTeamAndMemberWorkloadMetrics() {
        Long workspaceId = 10L;
        Long projectId = 20L;
        Long sprintId = 30L;

        when(workspaceRepository.existsById(workspaceId)).thenReturn(true);
        when(membershipRepository.existsByWorkspaceIdAndUserId(workspaceId, 1L)).thenReturn(true);
        when(membershipRepository.findAllByWorkspaceId(workspaceId)).thenReturn(List.of(
                new WorkspaceMembership(workspaceId, 1L, "OWNER"),
                new WorkspaceMembership(workspaceId, 2L, "MEMBER")
        ));

        Project project = new Project(workspaceId, "Alpha", "ALPHA", "", 1L);
        ReflectionTestUtils.setField(project, "id", projectId);
        when(projectRepository.findAllByWorkspaceIdOrderByCreatedAtDesc(workspaceId))
                .thenReturn(List.of(project));

        Issue firstIssue = new Issue(
                projectId,
                1L,
                "Investigate auth issue",
                "Investigate missing JWT role",
                "TASK",
                "IN_PROGRESS",
                "HIGH",
                1L,
                1L
        );
        firstIssue.updateAgileDetails(null, null, new BigDecimal("2"), null, null);
        ReflectionTestUtils.setField(firstIssue, "sprintId", sprintId);

        Issue secondIssue = new Issue(
                projectId,
                2L,
                "Resolve blocker",
                "A dependency is blocked",
                "BUG",
                "BLOCKED",
                "HIGH",
                1L,
                2L
        );
        secondIssue.updateAgileDetails(null, null, new BigDecimal("5"), null, null);
        ReflectionTestUtils.setField(secondIssue, "sprintId", sprintId);

        Issue thirdIssue = new Issue(
                projectId,
                3L,
                "Review notifications",
                "Check comment mention handling",
                "TASK",
                "DONE",
                "MEDIUM",
                1L,
                2L
        );
        thirdIssue.updateAgileDetails(null, null, new BigDecimal("3"), null, null);
        ReflectionTestUtils.setField(thirdIssue, "sprintId", sprintId);

        when(issueRepository.findAllByProjectIdOrderByIssueNumberAsc(projectId)).thenReturn(List.of(firstIssue, secondIssue, thirdIssue));
        when(sprintRepository.findAllById(anySet())).thenReturn(List.of(
                new Sprint(projectId, "Sprint 1", "Goal", LocalDate.now().minusDays(12), LocalDate.now().minusDays(1), 1L)
        ));

        when(userRepository.findById(1L)).thenReturn(Optional.of(new User("Alice Example", "alice@example.com", "hash")));
        when(userRepository.findById(2L)).thenReturn(Optional.of(new User("Bob Example", "bob@example.com", "hash")));

        WorkloadOverviewResponse overview = workloadService.getOverview(
                workspaceId,
                1L,
                null,
                null,
                null,
                null,
                null
        );

        assertEquals(2, overview.totalMembers());
        assertEquals(3, overview.totalIssues());
        assertEquals(1, overview.blockedIssues());
        assertTrue(overview.overloadedMembers().stream().anyMatch(member -> member.userId().equals(2L)));
        assertTrue(overview.members().stream().anyMatch(member -> member.userId().equals(1L)
                && member.assignedIssueCount() == 1));
    }

    @Test
    void getOverviewRejectsNonMember() {
        Long workspaceId = 10L;
        when(workspaceRepository.existsById(workspaceId)).thenReturn(true);
        when(membershipRepository.existsByWorkspaceIdAndUserId(workspaceId, 42L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> workloadService.getOverview(
                        workspaceId,
                        42L,
                        null,
                        null,
                        null,
                        null,
                        null
                )
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
