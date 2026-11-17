package com.heera.workflow.dto;

public record WorkflowApprovalStageResponse(
        Integer stageOrder,
        String name,
        String approverRole,
        Long approverUserId
) {
}
