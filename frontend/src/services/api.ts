
const API_BASE_URL = 'http://localhost:8080/api';

export type AuthUser = {
  userId: number;
  fullName: string;
  email: string;
};

export type LoginResponse = AuthUser & {
  accessToken: string;
  tokenType: string;
};

export type RegisterResponse = AuthUser & {
  workspaceId: number;
  workspaceName: string;
  role: string;
};

export type Project = {
  id: number;
  name: string;
  projectKey: string;
  description?: string | null;
  workspaceId: number;
};

export type IssueStatus =
  | 'OPEN'
  | 'IN_PROGRESS'
  | 'IN_REVIEW'
  | 'DONE';


export type Issue = {
  id: number;
  projectId: number;
  issueKey: string;
  summary: string;
  description?: string | null;
  issueType: 'TASK' | 'BUG' | 'STORY' | 'EPIC' | 'SUB_TASK';
  status: IssueStatus;
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
  reporterId: number;
  assigneeId: number | null;
  createdAt: string | null;
  updatedAt: string | null;
  epicId: number | null;
  parentIssueId: number | null;
  storyPoints: number | null;
  acceptanceCriteria: string | null;
  backlogRank: string | null;
  sprintId: number | null;
};

export type WorkspaceMember = {
  userId: number;
  fullName: string;
  email: string;
  role: string;
};

export type WorkspaceRole = 'OWNER' | 'ADMIN' | 'MEMBER';

export type WorkspaceDetails = {
  id: number;
  name: string;
  role: WorkspaceRole;
  createdAt: string;
};

export type WorkspaceInvitation = {
  id: number;
  workspaceId: number;
  workspaceName: string;
  inviterUserId: number;
  inviterName: string;
  inviteeUserId: number | null;
  inviteeName: string | null;
  inviteeEmail: string;
  role: WorkspaceRole;
  status: 'PENDING' | 'ACCEPTED' | 'DECLINED' | 'EXPIRED';
  createdAt: string;
  expiresAt: string;
  respondedAt: string | null;
};

export type WorkspaceAdminPermissions = {
  workspaceId: number;
  canRenameWorkspace: boolean;
  canAddMembers: boolean;
  canSendInvitations: boolean;
  canRemoveMembers: boolean;
  canChangeMemberRoles: boolean;
  canManagePermissions: boolean;
  canCreateProjects: boolean;
  canDeleteProjects: boolean;
  canManageProjectSettings: boolean;
};
export type IssueComment = {
  id: number;
  issueId: number;
  userId: number;
  authorName: string;
  content: string;
  createdAt: string;
  updatedAt: string;
};

export type IssueActivity = {
  id: number;
  issueId: number;
  actorId: number;
  actorName: string;
  action: string;
  fieldName: string | null;
  oldValue: string | null;
  newValue: string | null;
  createdAt: string;
};

export type SprintStatus = 'FUTURE' | 'ACTIVE' | 'COMPLETED';

export type Sprint = {
  id: number;
  projectId: number;
  name: string;
  goal: string | null;
  status: SprintStatus;
  startDate: string | null;
  endDate: string | null;
  createdBy: number;
  startedAt: string | null;
  completedAt: string | null;
  createdAt: string;
  updatedAt: string;
  totalIssueCount: number;
  completedIssueCount: number;
};

export type SprintReportIssueSnapshot = {
  issueId: number | null;
  issueKey: string;
  summary: string;
  issueType: string;
  priority: string;
  status: string;
  storyPoints: number | null;
  assigneeId: number | null;
};

export type SprintReportHistoryEvent = {
  id: number;
  issueId: number | null;
  issueKey: string;
  summary: string;
  eventType: string;
  issueStatus: string;
  storyPoints: number | null;
  actorUserId: number | null;
  eventAt: string;
};

export type SprintReportDailyProgress = {
  date: string;
  remainingStoryPoints: number;
  idealRemainingStoryPoints: number | null;
  completedStoryPoints: number;
  totalScopeStoryPoints: number;
};

export type SprintReport = {
  sprintId: number;
  sprintName: string;
  sprintStatus: SprintStatus;
  sprintGoal: string | null;
  startDate: string | null;
  endDate: string | null;
  startedAt: string | null;
  completedAt: string | null;
  committedBaselineAvailable: boolean;
  committedIssueCount: number;
  committedStoryPoints: number;
  completedIssueCount: number;
  completedStoryPoints: number;
  completionPercentage: number | null;
  carriedOverIssueCount: number;
  carriedOverStoryPoints: number;
  addedIssueCount: number;
  removedIssueCount: number;
  movedOutIssueCount: number;
  committedIssues: SprintReportIssueSnapshot[];
  completedIssues: SprintReportIssueSnapshot[];
  scopeChanges: SprintReportHistoryEvent[];
  carriedOverIssues: SprintReportHistoryEvent[];
  dailyProgress: SprintReportDailyProgress[];
};
export type SwimlaneMode = 'NONE' | 'ASSIGNEE' | 'PRIORITY' | 'EPIC';

export type KanbanSettings = {
  wipOpen: number | null;
  wipInProgress: number | null;
  wipInReview: number | null;
  wipDone: number | null;
  swimlaneMode: SwimlaneMode;
};
export type SprintRequest = {
  name: string;
  goal?: string | null;
  startDate?: string | null;
  endDate?: string | null;
};

const TOKEN_KEY = 'heera_access_token';
const USER_KEY = 'heera_user';
const WORKSPACE_KEY = 'heera_workspace';

export function getToken(): string | null {
  return localStorage.getItem(TOKEN_KEY);
}

export function getStoredUser(): AuthUser | null {
  const value = localStorage.getItem(USER_KEY);
  if (!value) return null;

  try {
    return JSON.parse(value) as AuthUser;
  } catch {
    localStorage.removeItem(USER_KEY);
    return null;
  }
}

export function getStoredWorkspace(): Pick<
  RegisterResponse,
  'workspaceId' | 'workspaceName' | 'role'
> | null {
  const value = localStorage.getItem(WORKSPACE_KEY);
  if (!value) return null;

  try {
    return JSON.parse(value) as Pick<
      RegisterResponse,
      'workspaceId' | 'workspaceName' | 'role'
    >;
  } catch {
    localStorage.removeItem(WORKSPACE_KEY);
    return null;
  }
}

export function saveLogin(response: LoginResponse): void {
  localStorage.setItem(TOKEN_KEY, response.accessToken);
  localStorage.setItem(
    USER_KEY,
    JSON.stringify({
      userId: response.userId,
      fullName: response.fullName,
      email: response.email,
    })
  );
}

export function saveRegistration(response: RegisterResponse): void {
  localStorage.setItem(
    USER_KEY,
    JSON.stringify({
      userId: response.userId,
      fullName: response.fullName,
      email: response.email,
    })
  );

  localStorage.setItem(
    WORKSPACE_KEY,
    JSON.stringify({
      workspaceId: response.workspaceId,
      workspaceName: response.workspaceName,
      role: response.role,
    })
  );
}

export function saveWorkspace(
  workspace: Pick<
    RegisterResponse,
    'workspaceId' | 'workspaceName' | 'role'
  >
): void {
  localStorage.setItem(WORKSPACE_KEY, JSON.stringify(workspace));
}

export function clearSession(): void {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
  localStorage.removeItem(WORKSPACE_KEY);
}

async function request<T>(
  path: string,
  options: RequestInit = {}
): Promise<T> {
  const token = getToken();

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers: {
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers,
    },
  });

  const responseText = await response.text();

  if (!response.ok) {
    let message = `Request failed (${response.status})`;

    if (responseText.trim()) {
      try {
        const data = JSON.parse(responseText) as {
          message?: string;
          detail?: string;
        };

        message = data.message || data.detail || message;
      } catch {
        message = responseText;
      }
    }

    if (response.status === 401) {
      clearSession();
    }

    throw new Error(message);
  }

  if (!responseText.trim()) {
    return undefined as T;
  }

  try {
    return JSON.parse(responseText) as T;
  } catch {
    throw new Error('Server returned an invalid JSON response.');
  }
}

export const api = {
  login(email: string, password: string) {
    return request<LoginResponse>('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password }),
    });
  },

  register(data: {
    fullName: string;
    email: string;
    password: string;
    workspaceName: string;
  }) {
    return request<RegisterResponse>('/auth/register', {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },

  getWorkspace(workspaceId: number) {
    return request<WorkspaceDetails>(
      `/workspaces/${workspaceId}`
    );
  },

  listWorkspaceMembers(workspaceId: number) {
    return request<WorkspaceMember[]>(
      `/workspaces/${workspaceId}/members`
    );
  },

  addWorkspaceMember(workspaceId: number, email: string) {
    return request<WorkspaceMember>(
      `/workspaces/${workspaceId}/members`,
      {
        method: 'POST',
        body: JSON.stringify({ email }),
      }
    );
  },

  updateWorkspaceMemberRole(
    workspaceId: number,
    userId: number,
    role: WorkspaceRole
  ) {
    return request<WorkspaceMember>(
      `/workspaces/${workspaceId}/members/${userId}/role`,
      {
        method: 'PATCH',
        body: JSON.stringify({ role }),
      }
    );
  },

  removeWorkspaceMember(workspaceId: number, userId: number) {
    return request<void>(
      `/workspaces/${workspaceId}/members/${userId}`,
      { method: 'DELETE' }
    );
  },

  createWorkspaceInvitation(
    workspaceId: number,
    email: string,
    role: WorkspaceRole
  ) {
    return request<WorkspaceInvitation>(
      `/workspaces/${workspaceId}/invitations`,
      {
        method: 'POST',
        body: JSON.stringify({ email, role }),
      }
    );
  },

  listMyInvitations() {
    return request<WorkspaceInvitation[]>('/workspaces/invitations');
  },

  acceptWorkspaceInvitation(invitationId: number) {
    return request<WorkspaceInvitation>(
      `/workspaces/invitations/${invitationId}/accept`,
      { method: 'POST' }
    );
  },

  declineWorkspaceInvitation(invitationId: number) {
    return request<WorkspaceInvitation>(
      `/workspaces/invitations/${invitationId}/decline`,
      { method: 'POST' }
    );
  },

  getWorkspaceAdminPermissions(workspaceId: number) {
    return request<WorkspaceAdminPermissions>(
      `/workspaces/${workspaceId}/admin-permissions`
    );
  },

  updateWorkspaceAdminPermissions(
    workspaceId: number,
    permissions: Omit<WorkspaceAdminPermissions, 'workspaceId'>
  ) {
    return request<WorkspaceAdminPermissions>(
      `/workspaces/${workspaceId}/admin-permissions`,
      {
        method: 'PUT',
        body: JSON.stringify(permissions),
      }
    );
  },
  listProjects(workspaceId: number) {
    return request<Project[]>(`/workspaces/${workspaceId}/projects`);
  },

  createProject(
    workspaceId: number,
    data: {
      name: string;
      projectKey: string;
      description?: string;
    }
  ) {
    return request<Project>(`/workspaces/${workspaceId}/projects`, {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },

  listIssues(workspaceId: number, projectId: number) {
    return request<Issue[]>(
      `/workspaces/${workspaceId}/projects/${projectId}/issues`
    );
  },

  createIssue(
    workspaceId: number,
    projectId: number,
    data: {
      summary: string;
      description?: string;
      issueType: Issue['issueType'];
      priority: Issue['priority'];
      assigneeId?: number;
      epicId?: number | null;
      parentIssueId?: number | null;
      storyPoints?: number | null;
      acceptanceCriteria?: string | null;
      backlogRank?: string | null;
    }
  ) {
    return request<Issue>(
      `/workspaces/${workspaceId}/projects/${projectId}/issues`,
      {
        method: 'POST',
        body: JSON.stringify(data),
      }
    );
  },

  updateIssue(
    workspaceId: number,
    projectId: number,
    issueId: number,
    data: {
      summary: string;
      description?: string | null;
      issueType: Issue['issueType'];
      priority: Issue['priority'];
      assigneeId: number | null;
      epicId: number | null;
      parentIssueId: number | null;
      storyPoints: number | null;
      acceptanceCriteria: string | null;
      backlogRank: string | null;
    sprintId: number | null;
    }
  ) {
    return request<Issue>(
      `/workspaces/${workspaceId}/projects/${projectId}/issues/${issueId}`,
      {
        method: 'PUT',
        body: JSON.stringify(data),
      }
    );
  },

  changeIssueStatus(
    workspaceId: number,
    projectId: number,
    issueId: number,
    status: IssueStatus
  ) {
    return request<Issue>(
      `/workspaces/${workspaceId}/projects/${projectId}/issues/${issueId}/status`,
      {
        method: 'PATCH',
        body: JSON.stringify({ status }),
      }
    );
  },

  listComments(
    workspaceId: number,
    projectId: number,
    issueId: number
  ) {
    return request<IssueComment[]>(
      `/workspaces/${workspaceId}/projects/${projectId}/issues/${issueId}/comments`
    );
  },

  createComment(
    workspaceId: number,
    projectId: number,
    issueId: number,
    content: string
  ) {
    return request<IssueComment>(
      `/workspaces/${workspaceId}/projects/${projectId}/issues/${issueId}/comments`,
      {
        method: 'POST',
        body: JSON.stringify({ content }),
      }
    );
  },

  updateComment(
    workspaceId: number,
    projectId: number,
    issueId: number,
    commentId: number,
    content: string
  ) {
    return request<IssueComment>(
      `/workspaces/${workspaceId}/projects/${projectId}/issues/${issueId}/comments/${commentId}`,
      {
        method: 'PUT',
        body: JSON.stringify({ content }),
      }
    );
  },

  deleteComment(
    workspaceId: number,
    projectId: number,
    issueId: number,
    commentId: number
  ) {
    return request<void>(
      `/workspaces/${workspaceId}/projects/${projectId}/issues/${issueId}/comments/${commentId}`,
      { method: 'DELETE' }
    );
  },

  listIssueActivity(
    workspaceId: number,
    projectId: number,
    issueId: number
  ) {
    return request<IssueActivity[]>(
      `/workspaces/${workspaceId}/projects/${projectId}/issues/${issueId}/activity`
    );
  },
    listSprints(workspaceId: number, projectId: number) {
    return request<Sprint[]>(
      `/workspaces/${workspaceId}/projects/${projectId}/sprints`
    );
  },

  createSprint(
    workspaceId: number,
    projectId: number,
    data: SprintRequest
  ) {
    return request<Sprint>(
      `/workspaces/${workspaceId}/projects/${projectId}/sprints`,
      {
        method: 'POST',
        body: JSON.stringify(data),
      }
    );
  },

  updateSprint(
    workspaceId: number,
    projectId: number,
    sprintId: number,
    data: SprintRequest
  ) {
    return request<Sprint>(
      `/workspaces/${workspaceId}/projects/${projectId}/sprints/${sprintId}`,
      {
        method: 'PUT',
        body: JSON.stringify(data),
      }
    );
  },

  deleteSprint(
    workspaceId: number,
    projectId: number,
    sprintId: number
  ) {
    return request<void>(
      `/workspaces/${workspaceId}/projects/${projectId}/sprints/${sprintId}`,
      { method: 'DELETE' }
    );
  },

  startSprint(
    workspaceId: number,
    projectId: number,
    sprintId: number
  ) {
    return request<Sprint>(
      `/workspaces/${workspaceId}/projects/${projectId}/sprints/${sprintId}/start`,
      { method: 'POST' }
    );
  },

  completeSprint(
    workspaceId: number,
    projectId: number,
    sprintId: number
  ) {
    return request<Sprint>(
      `/workspaces/${workspaceId}/projects/${projectId}/sprints/${sprintId}/complete`,
      { method: 'POST' }
    );
  },

  getSprintReport(
    workspaceId: number,
    projectId: number,
    sprintId: number
  ) {
    return request<SprintReport>(
      `/workspaces/${workspaceId}/projects/${projectId}/sprints/${sprintId}/report`
    );
  },
  getKanbanSettings(workspaceId: number, projectId: number) {
    return request<KanbanSettings>(
      `/workspaces/${workspaceId}/projects/${projectId}/kanban-settings`
    );
  },

  updateKanbanSettings(
    workspaceId: number,
    projectId: number,
    settings: Pick<KanbanSettings, 'wipOpen' | 'wipInProgress' | 'wipInReview' | 'wipDone'>
  ) {
    return request<KanbanSettings>(
      `/workspaces/${workspaceId}/projects/${projectId}/kanban-settings`,
      {
        method: 'PUT',
        body: JSON.stringify(settings),
      }
    );
  },

  updateKanbanPreference(
    workspaceId: number,
    projectId: number,
    swimlaneMode: SwimlaneMode
  ) {
    return request<KanbanSettings>(
      `/workspaces/${workspaceId}/projects/${projectId}/kanban-settings/preference`,
      {
        method: 'PUT',
        body: JSON.stringify({ swimlaneMode }),
      }
    );
  },
  getBacklog(workspaceId: number, projectId: number) {
    return request<Issue[]>(
      `/workspaces/${workspaceId}/projects/${projectId}/backlog`
    );
  },

  getSprintIssues(
    workspaceId: number,
    projectId: number,
    sprintId: number
  ) {
    return request<Issue[]>(
      `/workspaces/${workspaceId}/projects/${projectId}/sprints/${sprintId}/issues`
    );
  },

  addIssueToSprint(
    workspaceId: number,
    projectId: number,
    sprintId: number,
    issueId: number
  ) {
    return request<Issue>(
      `/workspaces/${workspaceId}/projects/${projectId}/sprints/${sprintId}/issues/${issueId}`,
      { method: 'POST' }
    );
  },

  removeIssueFromSprint(
    workspaceId: number,
    projectId: number,
    sprintId: number,
    issueId: number
  ) {
    return request<Issue>(
      `/workspaces/${workspaceId}/projects/${projectId}/sprints/${sprintId}/issues/${issueId}`,
      { method: 'DELETE' }
    );
  },
};

