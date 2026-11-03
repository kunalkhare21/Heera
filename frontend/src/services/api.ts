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

export type Issue = {
  id: number;
  projectId: number;
  issueKey: string;
  summary: string;
  description?: string | null;
  issueType: 'TASK' | 'BUG' | 'STORY' | 'EPIC';
  status: string;
  priority: 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
  reporterId: number;
  assigneeId: number | null;
  createdAt: string | null;
  updatedAt: string | null;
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

export function getStoredWorkspace(): Pick<RegisterResponse, 'workspaceId' | 'workspaceName' | 'role'> | null {
  const value = localStorage.getItem(WORKSPACE_KEY);
  if (!value) return null;

  try {
    return JSON.parse(value) as Pick<RegisterResponse, 'workspaceId' | 'workspaceName' | 'role'>;
  } catch {
    localStorage.removeItem(WORKSPACE_KEY);
    return null;
  }
}

export function saveLogin(response: LoginResponse): void {
  localStorage.setItem(TOKEN_KEY, response.accessToken);
  localStorage.setItem(USER_KEY, JSON.stringify({
    userId: response.userId,
    fullName: response.fullName,
    email: response.email,
  }));
}

export function saveRegistration(response: RegisterResponse): void {
  localStorage.setItem(USER_KEY, JSON.stringify({
    userId: response.userId,
    fullName: response.fullName,
    email: response.email,
  }));
  localStorage.setItem(WORKSPACE_KEY, JSON.stringify({
    workspaceId: response.workspaceId,
    workspaceName: response.workspaceName,
    role: response.role,
  }));
}

export function saveWorkspace(
  workspace: Pick<RegisterResponse, 'workspaceId' | 'workspaceName' | 'role'>
): void {
  localStorage.setItem(WORKSPACE_KEY, JSON.stringify(workspace));
}

export function clearSession(): void {
  localStorage.removeItem(TOKEN_KEY);
  localStorage.removeItem(USER_KEY);
  localStorage.removeItem(WORKSPACE_KEY);
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = getToken();

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    headers: {
      ...(options.body ? { 'Content-Type': 'application/json' } : {}),
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers,
    },
  });

  if (!response.ok) {
    let message = `Request failed (${response.status})`;

    try {
      const data = await response.json() as { message?: string; detail?: string };
      message = data.message || data.detail || message;
    } catch {
      // The response may not contain JSON.
    }

    if (response.status === 401) {
      clearSession();
    }

    throw new Error(message);
  }

  if (response.status === 204) return undefined as T;

  return response.json() as Promise<T>;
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

  listProjects(workspaceId: number) {
    return request<Project[]>(`/workspaces/${workspaceId}/projects`);
  },

  createProject(workspaceId: number, data: {
    name: string;
    projectKey: string;
    description?: string;
  }) {
    return request<Project>(`/workspaces/${workspaceId}/projects`, {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },

  listIssues(workspaceId: number, projectId: number) {
    return request<Issue[]>(`/workspaces/${workspaceId}/projects/${projectId}/issues`);
  },

  createIssue(workspaceId: number, projectId: number, data: {
    summary: string;
    description?: string;
    issueType: Issue['issueType'];
    priority: Issue['priority'];
    assigneeId?: number;
  }) {
    return request<Issue>(`/workspaces/${workspaceId}/projects/${projectId}/issues`, {
      method: 'POST',
      body: JSON.stringify(data),
    });
  },
};
