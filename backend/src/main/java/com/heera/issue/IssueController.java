package com.heera.issue;

import com.heera.issue.dto.ChangeIssueStatusRequest;
import com.heera.issue.dto.CreateIssueRequest;
import com.heera.issue.dto.IssueResponse;
import com.heera.issue.dto.UpdateIssueRequest;
import com.heera.issue.service.IssueService;
import com.heera.user.User;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/projects/{projectId}/issues")
public class IssueController {

    private final IssueService issueService;

    public IssueController(IssueService issueService) {
        this.issueService = issueService;
    }

    @GetMapping
    public List<IssueResponse> listIssues(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @AuthenticationPrincipal User user) {

        return issueService.listIssues(
                workspaceId,
                projectId,
                user.getId()
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IssueResponse createIssue(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateIssueRequest request) {

        return issueService.createIssue(
                workspaceId,
                projectId,
                user.getId(),
                request
        );
    }

    @PutMapping("/{issueId}")
    public IssueResponse updateIssue(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long issueId,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateIssueRequest request) {

        return issueService.updateIssue(
                workspaceId,
                projectId,
                issueId,
                user.getId(),
                request
        );
    }

    @PatchMapping("/{issueId}/status")
    public IssueResponse changeIssueStatus(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long issueId,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody ChangeIssueStatusRequest request) {

        return issueService.changeIssueStatus(
                workspaceId,
                projectId,
                issueId,
                user.getId(),
                request
        );
    }

        @DeleteMapping("/{issueId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteIssue(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long issueId,
            @AuthenticationPrincipal User user) {

        issueService.deleteIssue(
                workspaceId,
                projectId,
                issueId,
                user.getId()
        );
    }
}
