
package com.heera.issue.activity;

import com.heera.issue.Issue;
import com.heera.issue.IssueRepository;
import com.heera.issue.activity.dto.IssueActivityResponse;
import com.heera.project.Project;
import com.heera.project.ProjectRepository;
import com.heera.user.User;
import com.heera.user.UserRepository;
import com.heera.workspace.WorkspaceMembershipRepository;
import com.heera.workspace.WorkspaceRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class IssueActivityService {

    private final IssueActivityRepository activityRepository;
    private final IssueRepository issueRepository;
    private final ProjectRepository projectRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMembershipRepository membershipRepository;
    private final UserRepository userRepository;

    public IssueActivityService(
            IssueActivityRepository activityRepository,
            IssueRepository issueRepository,
            ProjectRepository projectRepository,
            WorkspaceRepository workspaceRepository,
            WorkspaceMembershipRepository membershipRepository,
            UserRepository userRepository) {

        this.activityRepository = activityRepository;
        this.issueRepository = issueRepository;
        this.projectRepository = projectRepository;
        this.workspaceRepository = workspaceRepository;
        this.membershipRepository = membershipRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void recordActivity(
            Long issueId,
            Long actorId,
            String action,
            String fieldName,
            String oldValue,
            String newValue) {

        IssueActivity activity = new IssueActivity(
                issueId,
                actorId,
                action,
                fieldName,
                oldValue,
                newValue
        );

        activityRepository.save(activity);
    }

    @Transactional(readOnly = true)
    public List<IssueActivityResponse> getIssueActivity(
            Long workspaceId,
            Long projectId,
            Long issueId,
            Long userId) {

        if (!workspaceRepository.existsById(workspaceId)
                || !membershipRepository.existsByWorkspaceIdAndUserId(
                        workspaceId, userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Workspace not found"
            );
        }

        projectRepository.findByIdAndWorkspaceId(projectId, workspaceId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Project not found"
                ));

        Issue issue = issueRepository.findByIdAndProjectId(
                        issueId, projectId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Issue not found"
                ));

        return activityRepository
                .findAllByIssueIdOrderByCreatedAtAscIdAsc(issue.getId())
                .stream()
                .map(activity -> {
                    User actor = userRepository.findById(
                                    activity.getActorId())
                            .orElseThrow(() -> new ResponseStatusException(
                                    HttpStatus.INTERNAL_SERVER_ERROR,
                                    "Activity references a missing user"
                            ));

                    return new IssueActivityResponse(
                            activity.getId(),
                            activity.getIssueId(),
                            activity.getActorId(),
                            actor.getFullName(),
                            activity.getAction(),
                            activity.getFieldName(),
                            activity.getOldValue(),
                            activity.getNewValue(),
                            activity.getCreatedAt()
                    );
                })
                .toList();
    }
}
