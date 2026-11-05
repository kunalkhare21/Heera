package com.heera.issue.service;

import com.heera.issue.Issue;
import com.heera.issue.IssueRepository;
import com.heera.issue.dto.ChangeIssueStatusRequest;
import com.heera.issue.dto.CreateIssueRequest;
import com.heera.issue.dto.IssueResponse;
import com.heera.issue.dto.IssueStatus;
import com.heera.issue.dto.UpdateIssueRequest;
import com.heera.project.Project;
import com.heera.project.ProjectRepository;
import com.heera.user.UserRepository;
import com.heera.workspace.WorkspaceMembershipRepository;
import com.heera.workspace.WorkspaceRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IssueServiceTest {

    @Mock
    private IssueRepository issueRepository;

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private WorkspaceRepository workspaceRepository;

    @Mock
    private WorkspaceMembershipRepository membershipRepository;

    @Mock
    private UserRepository userRepository;

    private IssueService service;

    @BeforeEach
    void setUp() {
        service = new IssueService(
                issueRepository,
                projectRepository,
                workspaceRepository,
                membershipRepository,
                userRepository
        );
    }

    @Test
    void createIssueReturnsGeneratedIssueKey() {
        Long workspaceId = 10L;
        Long projectId = 1L;
        Long userId = 1L;

        Project project = mock(Project.class);
        when(project.getId()).thenReturn(projectId);
        when(project.getProjectKey()).thenReturn("HAT");

        when(workspaceRepository.existsById(workspaceId)).thenReturn(true);
        when(membershipRepository.existsByWorkspaceIdAndUserId(
                workspaceId, userId)).thenReturn(true);
        when(projectRepository.findByIdAndWorkspaceIdForUpdate(
                projectId, workspaceId)).thenReturn(Optional.of(project));
        when(issueRepository.findMaxIssueNumberByProjectId(projectId))
                .thenReturn(0L);

        when(issueRepository.save(any(Issue.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        CreateIssueRequest request = new CreateIssueRequest(
                " Verify Issues API ",
                " Test description ",
                CreateIssueRequest.IssueType.TASK,
                CreateIssueRequest.IssuePriority.MEDIUM,
                null
        );

        IssueResponse response = service.createIssue(
                workspaceId, projectId, userId, request);

        assertEquals("HAT-1", response.issueKey());
        assertEquals("Verify Issues API", response.summary());
        assertEquals("Test description", response.description());
        assertEquals("TASK", response.issueType());
        assertEquals("OPEN", response.status());
        assertEquals("MEDIUM", response.priority());
        assertEquals(userId, response.reporterId());

        verify(issueRepository).save(any(Issue.class));
    }

    @Test
    void createIssueRejectsAssigneeWhoIsNotWorkspaceMember() {
        Long workspaceId = 10L;
        Long projectId = 1L;
        Long reporterId = 1L;
        Long assigneeId = 99L;

        Project project = mock(Project.class);

        when(workspaceRepository.existsById(workspaceId)).thenReturn(true);
        when(membershipRepository.existsByWorkspaceIdAndUserId(
                workspaceId, reporterId)).thenReturn(true);
        when(projectRepository.findByIdAndWorkspaceIdForUpdate(
                projectId, workspaceId)).thenReturn(Optional.of(project));
        when(userRepository.existsById(assigneeId)).thenReturn(true);
        when(membershipRepository.existsByWorkspaceIdAndUserId(
                workspaceId, assigneeId)).thenReturn(false);

        CreateIssueRequest request = new CreateIssueRequest(
                "Test invalid assignee",
                null,
                CreateIssueRequest.IssueType.TASK,
                CreateIssueRequest.IssuePriority.MEDIUM,
                assigneeId
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createIssue(
                        workspaceId, projectId, reporterId, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(issueRepository, never()).save(any());
    }

    @Test
    void nonMemberCannotListIssues() {
        Long workspaceId = 10L;
        Long projectId = 1L;
        Long userId = 99L;

        when(workspaceRepository.existsById(workspaceId)).thenReturn(true);
        when(membershipRepository.existsByWorkspaceIdAndUserId(
                workspaceId, userId)).thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.listIssues(workspaceId, projectId, userId)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(issueRepository, never())
                .findAllByProjectIdOrderByIssueNumberAsc(anyLong());
    }

    @Test
    void listIssuesReturnsIssuesInRepositoryOrder() {
        Long workspaceId = 10L;
        Long projectId = 1L;
        Long userId = 1L;

        Project project = mock(Project.class);
        when(project.getProjectKey()).thenReturn("HAT");

        Issue first = new Issue(
                projectId, 1L, "First issue", null,
                "TASK", "OPEN", "MEDIUM", userId, null);

        Issue second = new Issue(
                projectId, 2L, "Second issue", null,
                "BUG", "OPEN", "HIGH", userId, null);

        when(workspaceRepository.existsById(workspaceId)).thenReturn(true);
        when(membershipRepository.existsByWorkspaceIdAndUserId(
                workspaceId, userId)).thenReturn(true);
        when(projectRepository.findByIdAndWorkspaceId(
                projectId, workspaceId)).thenReturn(Optional.of(project));
        when(issueRepository.findAllByProjectIdOrderByIssueNumberAsc(projectId))
                .thenReturn(List.of(first, second));

        List<IssueResponse> responses = service.listIssues(
                workspaceId, projectId, userId);

        assertEquals(2, responses.size());
        assertEquals("HAT-1", responses.get(0).issueKey());
        assertEquals("HAT-2", responses.get(1).issueKey());
        assertEquals("First issue", responses.get(0).summary());
        assertEquals("Second issue", responses.get(1).summary());
    }

    @Test
    void updateIssueUpdatesIssueDetails() {
        Long workspaceId = 10L;
        Long projectId = 1L;
        Long issueId = 5L;
        Long userId = 2L;

        Project project = mock(Project.class);
        when(project.getProjectKey()).thenReturn("HAT");

        Issue issue = new Issue(
                projectId, 5L, "Old summary", "Old description",
                "TASK", "OPEN", "LOW", 1L, null);

        when(workspaceRepository.existsById(workspaceId)).thenReturn(true);
        when(membershipRepository.existsByWorkspaceIdAndUserId(
                workspaceId, userId)).thenReturn(true);
        when(projectRepository.findByIdAndWorkspaceId(
                projectId, workspaceId)).thenReturn(Optional.of(project));
        when(issueRepository.findByIdAndProjectId(
                issueId, projectId)).thenReturn(Optional.of(issue));

        UpdateIssueRequest request = new UpdateIssueRequest(
                "Updated summary",
                "Updated description",
                CreateIssueRequest.IssueType.BUG,
                CreateIssueRequest.IssuePriority.HIGH,
                null
        );

        IssueResponse response = service.updateIssue(
                workspaceId, projectId, issueId, userId, request);

        assertEquals("HAT-5", response.issueKey());
        assertEquals("Updated summary", response.summary());
        assertEquals("Updated description", response.description());
        assertEquals("BUG", response.issueType());
        assertEquals("HIGH", response.priority());
        assertNull(response.assigneeId());
        assertEquals("OPEN", response.status());
    }

    @Test
    void changeIssueStatusUpdatesStatus() {
        Long workspaceId = 10L;
        Long projectId = 1L;
        Long issueId = 5L;
        Long userId = 2L;

        Project project = mock(Project.class);
        when(project.getProjectKey()).thenReturn("HAT");

        Issue issue = new Issue(
                projectId, 5L, "Test issue", null,
                "TASK", "OPEN", "MEDIUM", 1L, null);

        when(workspaceRepository.existsById(workspaceId)).thenReturn(true);
        when(membershipRepository.existsByWorkspaceIdAndUserId(
                workspaceId, userId)).thenReturn(true);
        when(projectRepository.findByIdAndWorkspaceId(
                projectId, workspaceId)).thenReturn(Optional.of(project));
        when(issueRepository.findByIdAndProjectId(
                issueId, projectId)).thenReturn(Optional.of(issue));

        ChangeIssueStatusRequest request =
                new ChangeIssueStatusRequest(IssueStatus.IN_PROGRESS);

        IssueResponse response = service.changeIssueStatus(
                workspaceId, projectId, issueId, userId, request);

        assertEquals("HAT-5", response.issueKey());
        assertEquals("IN_PROGRESS", response.status());
    }

    @Test
    void updateIssueRejectsInvalidAssignee() {
        Long workspaceId = 10L;
        Long projectId = 1L;
        Long issueId = 5L;
        Long userId = 1L;
        Long invalidAssigneeId = 99L;

        Project project = mock(Project.class);

        Issue issue = new Issue(
                projectId, 5L, "Original summary", null,
                "TASK", "OPEN", "MEDIUM", userId, null);

        when(workspaceRepository.existsById(workspaceId)).thenReturn(true);
        when(membershipRepository.existsByWorkspaceIdAndUserId(
                workspaceId, userId)).thenReturn(true);
        when(projectRepository.findByIdAndWorkspaceId(
                projectId, workspaceId)).thenReturn(Optional.of(project));
        when(issueRepository.findByIdAndProjectId(
                issueId, projectId)).thenReturn(Optional.of(issue));
        when(userRepository.existsById(invalidAssigneeId)).thenReturn(true);
        when(membershipRepository.existsByWorkspaceIdAndUserId(
                workspaceId, invalidAssigneeId)).thenReturn(false);

        UpdateIssueRequest request = new UpdateIssueRequest(
                "Updated summary",
                null,
                CreateIssueRequest.IssueType.TASK,
                CreateIssueRequest.IssuePriority.HIGH,
                invalidAssigneeId
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updateIssue(
                        workspaceId, projectId, issueId, userId, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("Original summary", issue.getSummary());
    }

    @Test
    void nonMemberCannotUpdateIssue() {
        Long workspaceId = 10L;
        Long projectId = 1L;
        Long issueId = 5L;
        Long userId = 99L;

        when(workspaceRepository.existsById(workspaceId)).thenReturn(true);
        when(membershipRepository.existsByWorkspaceIdAndUserId(
                workspaceId, userId)).thenReturn(false);

        UpdateIssueRequest request = new UpdateIssueRequest(
                "Updated summary",
                null,
                CreateIssueRequest.IssueType.TASK,
                CreateIssueRequest.IssuePriority.MEDIUM,
                null
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updateIssue(
                        workspaceId, projectId, issueId, userId, request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(issueRepository, never())
                .findByIdAndProjectId(anyLong(), anyLong());
    }

    @Test
    void updateIssueRejectsIssueFromAnotherProject() {
        Long workspaceId = 10L;
        Long projectId = 1L;
        Long issueId = 5L;
        Long userId = 1L;

        Project project = mock(Project.class);

        when(workspaceRepository.existsById(workspaceId)).thenReturn(true);
        when(membershipRepository.existsByWorkspaceIdAndUserId(
                workspaceId, userId)).thenReturn(true);
        when(projectRepository.findByIdAndWorkspaceId(
                projectId, workspaceId)).thenReturn(Optional.of(project));
        when(issueRepository.findByIdAndProjectId(
                issueId, projectId)).thenReturn(Optional.empty());

        UpdateIssueRequest request = new UpdateIssueRequest(
                "Updated summary",
                null,
                CreateIssueRequest.IssueType.TASK,
                CreateIssueRequest.IssuePriority.MEDIUM,
                null
        );

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.updateIssue(
                        workspaceId, projectId, issueId, userId, request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }
}
