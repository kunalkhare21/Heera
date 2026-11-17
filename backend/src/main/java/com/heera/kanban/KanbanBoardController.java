package com.heera.kanban;

import com.heera.issue.dto.IssueResponse;
import com.heera.kanban.dto.DuplicateKanbanBoardRequest;
import com.heera.kanban.dto.KanbanBoardListResponse;
import com.heera.kanban.dto.KanbanBoardMoveRequest;
import com.heera.kanban.dto.KanbanBoardRequest;
import com.heera.kanban.dto.KanbanBoardResponse;
import com.heera.kanban.service.KanbanBoardService;
import com.heera.user.User;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(
        "/api/workspaces/{workspaceId}/projects/{projectId}/kanban/boards")
public class KanbanBoardController {

    private final KanbanBoardService boardService;

    public KanbanBoardController(KanbanBoardService boardService) {
        this.boardService = boardService;
    }

    @GetMapping
    public KanbanBoardListResponse listBoards(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @AuthenticationPrincipal User user) {
        return boardService.listBoards(
                workspaceId, projectId, user.getId());
    }

    @PostMapping
    public KanbanBoardResponse createBoard(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody KanbanBoardRequest request) {
        return boardService.createBoard(
                workspaceId, projectId, user.getId(), request);
    }

    @PutMapping("/{boardId}")
    public KanbanBoardResponse updateBoard(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long boardId,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody KanbanBoardRequest request) {
        return boardService.updateBoard(
                workspaceId, projectId, boardId, user.getId(), request);
    }

    @PostMapping("/{boardId}/duplicate")
    public KanbanBoardResponse duplicateBoard(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long boardId,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody DuplicateKanbanBoardRequest request) {
        return boardService.duplicateBoard(
                workspaceId, projectId, boardId, user.getId(), request);
    }

    @DeleteMapping("/{boardId}")
    public void deleteBoard(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long boardId,
            @AuthenticationPrincipal User user) {
        boardService.deleteBoard(
                workspaceId, projectId, boardId, user.getId());
    }

    @PostMapping("/{boardId}/select")
    public KanbanBoardListResponse selectBoard(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long boardId,
            @AuthenticationPrincipal User user) {
        return boardService.selectBoard(
                workspaceId, projectId, boardId, user.getId());
    }

    @PostMapping("/{boardId}/issues/{issueId}/move")
    public IssueResponse moveIssue(
            @PathVariable Long workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long boardId,
            @PathVariable Long issueId,
            @AuthenticationPrincipal User user,
            @Valid @RequestBody KanbanBoardMoveRequest request) {
        return boardService.moveIssue(
                workspaceId,
                projectId,
                boardId,
                issueId,
                request.statusId(),
                user.getId()
        );
    }
}
