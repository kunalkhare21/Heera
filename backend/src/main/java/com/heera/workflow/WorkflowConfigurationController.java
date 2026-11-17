package com.heera.workflow;

import com.heera.user.User;
import com.heera.workflow.dto.CreateWorkflowStatusRequest;
import com.heera.workflow.dto.UpdateWorkflowStatusRequest;
import com.heera.workflow.dto.WorkflowConfigurationResponse;
import com.heera.workflow.dto.WorkflowStatusActiveRequest;
import com.heera.workflow.dto.WorkflowStatusResponse;
import com.heera.workflow.dto.WorkflowTransitionRequest;
import com.heera.workflow.dto.WorkflowTransitionRulesRequest;
import com.heera.workflow.dto.WorkflowTransitionRulesResponse;
import com.heera.workflow.dto.WorkflowTransitionResponse;
import com.heera.workflow.service.WorkflowConfigurationService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/workspaces/{workspaceId}/projects/{projectId}/workflow")
public class WorkflowConfigurationController {

    private final WorkflowConfigurationService workflowConfigurationService;

    public WorkflowConfigurationController(
            WorkflowConfigurationService workflowConfigurationService) {
        this.workflowConfigurationService = workflowConfigurationService;
    }

    @GetMapping
    public WorkflowConfigurationResponse getConfiguration(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @AuthenticationPrincipal User user) {

        return workflowConfigurationService.getConfiguration(
                workspaceId, projectId, user.getId());
    }

    @PostMapping("/statuses")
    @ResponseStatus(HttpStatus.CREATED)
    public WorkflowStatusResponse createStatus(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateWorkflowStatusRequest request) {

        return workflowConfigurationService.createStatus(
                workspaceId, projectId, user.getId(), request);
    }

    @PutMapping("/statuses/{statusId}")
    public WorkflowStatusResponse updateStatus(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long statusId,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody UpdateWorkflowStatusRequest request) {

        return workflowConfigurationService.updateStatus(
                workspaceId, projectId, user.getId(), statusId, request);
    }

    @PatchMapping("/statuses/{statusId}/active")
    public WorkflowStatusResponse changeStatusActive(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long statusId,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody WorkflowStatusActiveRequest request) {

        return workflowConfigurationService.changeStatusActive(
                workspaceId, projectId, user.getId(),
                statusId, request.active());
    }

    @PutMapping("/statuses/{statusId}/initial")
    public WorkflowStatusResponse setInitialStatus(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long statusId,
            @AuthenticationPrincipal User user) {

        return workflowConfigurationService.setInitialStatus(
                workspaceId, projectId, user.getId(), statusId);
    }

    @PutMapping("/transitions/{transitionId}/rules")
    public WorkflowTransitionRulesResponse saveTransitionRules(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long transitionId,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody WorkflowTransitionRulesRequest request) {

        return workflowConfigurationService.saveTransitionRules(
                workspaceId,
                projectId,
                user.getId(),
                transitionId,
                request);
    }
    @PutMapping("/transitions")
    public WorkflowTransitionResponse saveTransition(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody WorkflowTransitionRequest request) {

        return workflowConfigurationService.saveTransition(
                workspaceId, projectId, user.getId(), request);
    }
}