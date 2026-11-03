package com.heera.issue;

import com.heera.issue.dto.CreateIssueRequest;
import com.heera.issue.dto.IssueResponse;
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
}
