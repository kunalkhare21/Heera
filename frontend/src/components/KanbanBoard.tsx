import { useEffect, useMemo, useState } from 'react';
import {
  Bug, Circle, Clock3, GripVertical, ListTodo, Search,
} from 'lucide-react';
import type { Issue, IssueStatus, WorkspaceMember, KanbanSettings } from '../services/api';

type KanbanBoardProps = {
  currentUserId: number;
  issues: Issue[];
  members: WorkspaceMember[];
  settings: KanbanSettings | null;
  canManageSettings: boolean;
  settingsLoading: boolean;
  settingsError: string;
  onSaveSettings: (settings: Pick<KanbanSettings, 'wipOpen' | 'wipInProgress' | 'wipInReview' | 'wipDone'>) => Promise<KanbanSettings>;
  onSavePreference: (mode: KanbanSettings['swimlaneMode']) => Promise<KanbanSettings>;
  onIssueClick: (issue: Issue) => void;
  onStatusChange: (issueId: number, status: IssueStatus) => Promise<Issue>;
};

type SwimlaneMode = KanbanSettings['swimlaneMode'];

type LaneGroup = {
  key: string;
  label: string;
  issues: Issue[];
};

const columns: {
  status: IssueStatus;
  title: string;
  description: string;
}[] = [
  { status: 'OPEN', title: 'Open', description: 'Ready to be started' },
  { status: 'IN_PROGRESS', title: 'In Progress', description: 'Currently being worked on' },
  { status: 'IN_REVIEW', title: 'In Review', description: 'Awaiting review' },
  { status: 'DONE', title: 'Done', description: 'Completed work' },
];

const priorityOrder = ['CRITICAL', 'HIGH', 'MEDIUM', 'LOW'];

export default function KanbanBoard({
  currentUserId,
  issues,
  members,
  settings,
  canManageSettings,
  settingsLoading,
  settingsError,
  onSaveSettings,
  onSavePreference,
  onIssueClick,
  onStatusChange,
}: KanbanBoardProps) {
  const [search, setSearch] = useState('');
  const [quickFilter, setQuickFilter] = useState<'ALL' | 'MINE' | 'UNASSIGNED'>('ALL');
  const [priorityFilter, setPriorityFilter] = useState('ALL');
  const [typeFilter, setTypeFilter] = useState('ALL');
  const [swimlane, setSwimlane] = useState<SwimlaneMode>('NONE');
  const [wipLimits, setWipLimits] = useState<Record<IssueStatus, string>>({
    OPEN: '',
    IN_PROGRESS: '',
    IN_REVIEW: '',
    DONE: '',
  });
  const [settingsSaving, setSettingsSaving] = useState(false);
  const [preferenceSaving, setPreferenceSaving] = useState(false);
  const [settingsNotice, setSettingsNotice] = useState('');
  const [draggedIssueId, setDraggedIssueId] = useState<number | null>(null);
  const [dragOverStatus, setDragOverStatus] = useState<IssueStatus | null>(null);
  const [busyIssueIds, setBusyIssueIds] = useState<number[]>([]);
  const [moveError, setMoveError] = useState('');

  useEffect(() => {
    if (!settings) return;

    setSwimlane(settings.swimlaneMode);
    setWipLimits({
      OPEN: settings.wipOpen == null ? '' : String(settings.wipOpen),
      IN_PROGRESS: settings.wipInProgress == null ? '' : String(settings.wipInProgress),
      IN_REVIEW: settings.wipInReview == null ? '' : String(settings.wipInReview),
      DONE: settings.wipDone == null ? '' : String(settings.wipDone),
    });
  }, [settings]);
  const filteredIssues = useMemo(() => {
    const term = search.trim().toLowerCase();

    return issues.filter((issue) => {
      const matchesSearch = !term || [
        issue.issueKey,
        issue.summary,
        issue.description ?? '',
        issue.issueType,
        issue.priority,
        issue.status,
      ].some((value) => value.toLowerCase().includes(term));

      const matchesQuickFilter =
        quickFilter === 'ALL' ||
        (quickFilter === 'MINE' && issue.assigneeId === currentUserId) ||
        (quickFilter === 'UNASSIGNED' && issue.assigneeId === null);

      const matchesPriority =
        priorityFilter === 'ALL' || issue.priority === priorityFilter;

      const matchesType =
        typeFilter === 'ALL' || issue.issueType === typeFilter;

      return matchesSearch && matchesQuickFilter &&
        matchesPriority && matchesType;
    });
  }, [
    issues,
    search,
    quickFilter,
    priorityFilter,
    typeFilter,
    currentUserId,
  ]);

  const laneGroups = useMemo<LaneGroup[]>(() => {
    if (swimlane === 'NONE') {
      return [{ key: 'all', label: 'All issues', issues: filteredIssues }];
    }

    if (swimlane === 'ASSIGNEE') {
      const groups: LaneGroup[] = members
        .map((member) => ({
          key: `assignee-${member.userId}`,
          label: member.fullName,
          issues: filteredIssues.filter(
            (issue) => issue.assigneeId === member.userId
          ),
        }))
        .filter((group) => group.issues.length > 0);

      const unknownIssues = filteredIssues.filter(
        (issue) =>
          issue.assigneeId !== null &&
          !members.some((member) => member.userId === issue.assigneeId)
      );

      if (unknownIssues.length > 0) {
        groups.push({
          key: 'unknown-assignee',
          label: 'Other assignees',
          issues: unknownIssues,
        });
      }

      const unassignedIssues = filteredIssues.filter(
        (issue) => issue.assigneeId === null
      );

      if (unassignedIssues.length > 0) {
        groups.push({
          key: 'unassigned',
          label: 'Unassigned',
          issues: unassignedIssues,
        });
      }

      return groups;
    }

    if (swimlane === 'PRIORITY') {
      return priorityOrder
        .map((priority) => ({
          key: `priority-${priority}`,
          label: priority.charAt(0) + priority.slice(1).toLowerCase(),
          issues: filteredIssues.filter(
            (issue) => issue.priority === priority
          ),
        }))
        .filter((group) => group.issues.length > 0);
    }

    const epicGroups = new Map<string, LaneGroup>();

    filteredIssues.forEach((issue) => {
      const epic = issue.epicId !== null
        ? issues.find(
            (candidate) =>
              candidate.id === issue.epicId &&
              candidate.issueType === 'EPIC'
          )
        : undefined;

      const key = epic ? `epic-${epic.id}` : 'no-epic';
      const label = epic
        ? `${epic.issueKey} · ${epic.summary}`
        : 'No Epic';

      if (!epicGroups.has(key)) {
        epicGroups.set(key, { key, label, issues: [] });
      }

      epicGroups.get(key)!.issues.push(issue);
    });

    return Array.from(epicGroups.values()).sort((a, b) => {
      if (a.key === 'no-epic') return 1;
      if (b.key === 'no-epic') return -1;
      return a.label.localeCompare(b.label);
    });
  }, [swimlane, filteredIssues, members, issues]);

  async function moveIssue(issue: Issue, targetStatus: IssueStatus) {
    if (issue.status === targetStatus || busyIssueIds.includes(issue.id)) {
      return;
    }

    setMoveError('');
    setBusyIssueIds((current) => [...current, issue.id]);

    try {
      await onStatusChange(issue.id, targetStatus);
    } catch (error) {
      setMoveError(
        error instanceof Error ? error.message : 'Unable to move this issue.'
      );
    } finally {
      setBusyIssueIds((current) =>
        current.filter((id) => id !== issue.id)
      );
      setDraggedIssueId(null);
      setDragOverStatus(null);
    }
  }

  function handleDrop(
    event: React.DragEvent<HTMLDivElement>,
    status: IssueStatus
  ) {
    event.preventDefault();

    if (draggedIssueId === null) return;

    const issue = issues.find((item) => item.id === draggedIssueId);

    setDragOverStatus(null);
    setDraggedIssueId(null);

    if (issue) {
      void moveIssue(issue, status);
    }
  }

  function renderIssueCard(issue: Issue) {
    const assignee = members.find(
      (member) => member.userId === issue.assigneeId
    );

    const isBusy = busyIssueIds.includes(issue.id);

    return (
      <article
        key={issue.id}
        className={`kanban-card ${isBusy ? 'kanban-card-busy' : ''}`}
        draggable={!isBusy}
        onDragStart={(event) => {
          event.dataTransfer.effectAllowed = 'move';
          event.dataTransfer.setData('text/plain', String(issue.id));
          setDraggedIssueId(issue.id);
        }}
        onDragEnd={() => {
          setDraggedIssueId(null);
          setDragOverStatus(null);
        }}
        onClick={() => {
          if (!isBusy) onIssueClick(issue);
        }}
        onKeyDown={(event) => {
          if (event.key === 'Enter' || event.key === ' ') {
            event.preventDefault();
            if (!isBusy) onIssueClick(issue);
          }
        }}
        tabIndex={0}
        role="button"
        aria-label={`Open ${issue.issueKey}: ${issue.summary}`}
      >
        <div className="kanban-card-top">
          <span className="issue-key">{issue.issueKey}</span>
          <GripVertical size={16} className="kanban-drag-handle" />
        </div>

        <strong className="kanban-card-summary">
          {issue.summary}
        </strong>

        <div className="kanban-card-meta">
          <span className="type-cell">
            {issue.issueType === 'BUG'
              ? <Bug size={13} />
              : <ListTodo size={13} />}
            {issue.issueType.replace('_', ' ')}
          </span>

          <span className={`priority priority-${issue.priority.toLowerCase()}`}>
            {issue.priority}
          </span>
        </div>

        <div className="kanban-card-footer">
          <span className="kanban-assignee">
            {assignee
              ? assignee.fullName
              : issue.assigneeId !== null
                ? `User #${issue.assigneeId}`
                : 'Unassigned'}
          </span>

          <span className="kanban-points">
            {issue.storyPoints !== null && (
              <>
                <Clock3 size={12} />
                {issue.storyPoints} pts
              </>
            )}
          </span>
        </div>

        {isBusy && (
          <span className="kanban-moving">Updating status...</span>
        )}
      </article>
    );
  }

  async function saveWipLimits() {
    const values = Object.values(wipLimits);

    for (const value of values) {
      if (value.trim() === '') continue;

      const parsed = Number(value);
      if (!Number.isInteger(parsed) || parsed < 1) {
        setSettingsNotice('WIP limits must be positive whole numbers.');
        return;
      }
    }

    setSettingsSaving(true);
    setSettingsNotice('');

    try {
      await onSaveSettings({
        wipOpen: wipLimits.OPEN.trim() === '' ? null : Number(wipLimits.OPEN),
        wipInProgress: wipLimits.IN_PROGRESS.trim() === '' ? null : Number(wipLimits.IN_PROGRESS),
        wipInReview: wipLimits.IN_REVIEW.trim() === '' ? null : Number(wipLimits.IN_REVIEW),
        wipDone: wipLimits.DONE.trim() === '' ? null : Number(wipLimits.DONE),
      });
      setSettingsNotice('WIP limits saved for this project.');
    } catch {
      // The parent displays the API error.
    } finally {
      setSettingsSaving(false);
    }
  }

  return (
    <section className="kanban-board">
      <div className="kanban-toolbar">
        <div>
          <h3>Board overview</h3>
          <p className="muted">
            {filteredIssues.length} of {issues.length} issues · Drag cards to change status
          </p>
        </div>

        <label className="kanban-search">
          <Search size={16} />
          <input
            type="search"
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            placeholder="Search issues..."
            aria-label="Search Kanban issues"
          />
        </label>

        <div className="kanban-filters">
          <div className="kanban-filter-group">
            <button
              type="button"
              className={quickFilter === 'ALL' ? 'active' : ''}
              onClick={() => setQuickFilter('ALL')}
            >
              All issues
            </button>
            <button
              type="button"
              className={quickFilter === 'MINE' ? 'active' : ''}
              onClick={() => setQuickFilter('MINE')}
            >
              My issues
            </button>
            <button
              type="button"
              className={quickFilter === 'UNASSIGNED' ? 'active' : ''}
              onClick={() => setQuickFilter('UNASSIGNED')}
            >
              Unassigned
            </button>
          </div>

          <select
            aria-label="Filter by priority"
            value={priorityFilter}
            onChange={(event) => setPriorityFilter(event.target.value)}
          >
            <option value="ALL">All priorities</option>
            <option value="CRITICAL">Critical</option>
            <option value="HIGH">High</option>
            <option value="MEDIUM">Medium</option>
            <option value="LOW">Low</option>
          </select>

          <select
            aria-label="Filter by issue type"
            value={typeFilter}
            onChange={(event) => setTypeFilter(event.target.value)}
          >
            <option value="ALL">All issue types</option>
            <option value="EPIC">Epic</option>
            <option value="STORY">Story</option>
            <option value="TASK">Task</option>
            <option value="BUG">Bug</option>
            <option value="SUB_TASK">Sub-task</option>
          </select>

          <select
            aria-label="Group Kanban issues by"
            value={swimlane}
            disabled={settingsLoading || preferenceSaving}
            onChange={async (event) => {
              const mode = event.target.value as SwimlaneMode;
              setPreferenceSaving(true);
              setSettingsNotice('');

              try {
                await onSavePreference(mode);
                setSettingsNotice('Swimlane preference saved.');
              } catch {
                // The parent displays the API error.
              } finally {
                setPreferenceSaving(false);
              }
            }}
          >
            <option value="NONE">No swimlanes</option>
            <option value="ASSIGNEE">Group by assignee</option>
            <option value="PRIORITY">Group by priority</option>
            <option value="EPIC">Group by Epic</option>
          </select>
        </div>

        <div className="kanban-settings-actions">
          {settingsLoading && (
            <span className="muted">Loading project settings...</span>
          )}

          {settingsError && (
            <span className="error-text" role="alert">{settingsError}</span>
          )}

          {settingsNotice && (
            <span className="muted" role="status">{settingsNotice}</span>
          )}

          {canManageSettings && (
            <button
              type="button"
              className="primary-button"
              disabled={settingsLoading || settingsSaving || !settings}
              onClick={saveWipLimits}
            >
              {settingsSaving ? 'Saving limits...' : 'Save WIP limits'}
            </button>
          )}
        </div>
      </div>

      {moveError && (
        <div className="error-text kanban-error" role="alert">
          {moveError}
        </div>
      )}

      <div className="kanban-swimlane-board">
        <div className="kanban-swimlane-header">
          <div className="kanban-lane-label-heading">
            {swimlane === 'NONE' ? 'Issues' : 'Swimlane'}
          </div>

          {columns.map((column) => {

            const wipCount = issues.filter(
              (issue) => issue.status === column.status
            ).length;

            const limitText = wipLimits[column.status];
            const limit = limitText.trim() === '' ? null : Number(limitText);
            const isOverLimit = limit !== null && wipCount > limit;

            return (
              <div
                className={`kanban-swimlane-column-heading ${
                  isOverLimit ? 'kanban-wip-exceeded' : ''
                }`}
                key={column.status}
              >
                <div>
                  <h4>
                    <Circle
                      size={10}
                      className={`kanban-status-dot kanban-dot-${column.status.toLowerCase()}`}
                    />
                    {column.title}
                  </h4>
                  <p>{column.description}</p>
                  <label className="kanban-wip-control">
                    WIP limit
                    <input
                      type="number"
                      min="1"
                      step="1"
                      value={limitText}
                      placeholder="Unlimited"
                      aria-label={`${column.title} WIP limit`}
                      disabled={!canManageSettings || settingsLoading || settingsSaving}
                      onChange={(event) =>
                        setWipLimits((current) => ({
                          ...current,
                          [column.status]: event.target.value,
                        }))
                      }
                    />
                  </label>
                  {isOverLimit && (
                    <span className="kanban-wip-warning">
                      Over limit by {wipCount - limit!}
                    </span>
                  )}
                </div>
                <span className="kanban-count">
                  {wipCount}{limit !== null ? ` / ${limit}` : ''}
                </span>
              </div>
            );
          })}
        </div>

        {laneGroups.length === 0 ? (
          <div className="kanban-empty kanban-board-empty">
            No issues match the selected filters.
          </div>
        ) : (
          laneGroups.map((lane) => (
            <div className="kanban-swimlane-row" key={lane.key}>
              <div className="kanban-lane-label">
                <strong>{lane.label}</strong>
                <span>{lane.issues.length} issues</span>
              </div>

              {columns.map((column) => {
                const columnIssues = lane.issues.filter(
                  (issue) => issue.status === column.status
                );

                return (
                  <div
                    key={`${lane.key}-${column.status}`}
                    className={`kanban-swimlane-cell ${
                      dragOverStatus === column.status
                        ? 'kanban-column-drag-over'
                        : ''
                    }`}
                    onDragOver={(event) => {
                      event.preventDefault();
                      setDragOverStatus(column.status);
                    }}
                    onDragLeave={(event) => {
                      if (
                        !event.currentTarget.contains(
                          event.relatedTarget as Node | null
                        )
                      ) {
                        setDragOverStatus(null);
                      }
                    }}
                    onDrop={(event) => handleDrop(event, column.status)}
                  >
                    {columnIssues.length === 0 ? (
                      <div className="kanban-empty">
                        No issues
                      </div>
                    ) : (
                      columnIssues.map(renderIssueCard)
                    )}
                  </div>
                );
              })}
            </div>
          ))
        )}
      </div>
    </section>
  );
}

