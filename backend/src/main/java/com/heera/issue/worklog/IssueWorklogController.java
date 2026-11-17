package com.heera.issue.worklog;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/projects/{projectId}/issues/{issueId}")
public class IssueWorklogController {

    private final IssueWorklogService worklogService;

    public IssueWorklogController(IssueWorklogService worklogService) {
        this.worklogService = worklogService;
    }

    @GetMapping("/worklogs")
    public List<IssueWorklogResponse> listWorklogs(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long issueId,
            @AuthenticationPrincipal com.heera.user.User user) {
        return worklogService.listWorklogs(workspaceId, projectId, issueId, user.getId());
    }

    @PostMapping("/worklogs")
    @ResponseStatus(HttpStatus.CREATED)
    public IssueWorklogResponse createWorklog(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long issueId,
            @AuthenticationPrincipal com.heera.user.User user,
            @Valid @RequestBody IssueWorklogRequest request) {
        return worklogService.createWorklog(
                workspaceId,
                projectId,
                issueId,
                user.getId(),
                request
        );
    }

    @PutMapping("/worklogs/{worklogId}")
    public IssueWorklogResponse updateWorklog(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long issueId,
            @PathVariable Long worklogId,
            @AuthenticationPrincipal com.heera.user.User user,
            @Valid @RequestBody IssueWorklogRequest request) {
        return worklogService.updateWorklog(
                workspaceId,
                projectId,
                issueId,
                worklogId,
                user.getId(),
                request
        );
    }

    @DeleteMapping("/worklogs/{worklogId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteWorklog(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long issueId,
            @PathVariable Long worklogId,
            @AuthenticationPrincipal com.heera.user.User user) {
        worklogService.deleteWorklog(
                workspaceId,
                projectId,
                issueId,
                worklogId,
                user.getId()
        );
    }
}
