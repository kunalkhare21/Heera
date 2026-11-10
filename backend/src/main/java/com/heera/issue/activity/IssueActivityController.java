package com.heera.issue.activity;

import com.heera.issue.activity.dto.IssueActivityResponse;
import com.heera.user.User;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(
        "/api/workspaces/{workspaceId}/projects/{projectId}/issues/{issueId}/activity"
)
public class IssueActivityController {

    private final IssueActivityService activityService;

    public IssueActivityController(
            IssueActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping
    public List<IssueActivityResponse> getIssueActivity(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long issueId,
            @AuthenticationPrincipal User user) {

        return activityService.getIssueActivity(
                workspaceId,
                projectId,
                issueId,
                user.getId()
        );
    }
}
