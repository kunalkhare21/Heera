import { useEffect, useState, type FormEvent } from 'react';
import {
  Activity, ArrowRight, Bell, CheckCircle2, CircleHelp, FolderKanban,
  LayoutDashboard, ListTodo, LogOut, Plus, RefreshCw, Search, Settings,
  ShieldCheck, Users, X, Bug, Zap, ChevronDown
} from 'lucide-react';
import {
  api, clearSession, getStoredUser, getStoredWorkspace, getToken,
  saveLogin, saveRegistration, type AuthUser, type Issue, type Project,
  type RegisterResponse
} from './services/api';

type AuthMode = 'login' | 'register';

function App() {
  const [mode, setMode] = useState<AuthMode>('login');
  const [user, setUser] = useState<AuthUser | null>(() => getToken() ? getStoredUser() : null);
  const [workspace, setWorkspace] = useState(() => getStoredWorkspace());
  const [workspaceInput, setWorkspaceInput] = useState(() => {
    const saved = getStoredWorkspace();
    return saved ? String(saved.workspaceId) : '';
  });

  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [fullName, setFullName] = useState('');
  const [workspaceName, setWorkspaceName] = useState('');
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [busy, setBusy] = useState(false);

  const [projects, setProjects] = useState<Project[]>([]);
  const [selectedProjectId, setSelectedProjectId] = useState<number | null>(null);
  const [issues, setIssues] = useState<Issue[]>([]);
  const [loadingData, setLoadingData] = useState(false);
  const [showProjectForm, setShowProjectForm] = useState(false);
  const [showIssueForm, setShowIssueForm] = useState(false);

  const [projectName, setProjectName] = useState('');
  const [projectKey, setProjectKey] = useState('');
  const [projectDescription, setProjectDescription] = useState('');

  const [summary, setSummary] = useState('');
  const [description, setDescription] = useState('');
  const [issueType, setIssueType] = useState<Issue['issueType']>('TASK');
  const [priority, setPriority] = useState<Issue['priority']>('MEDIUM');

  const workspaceId = workspace?.workspaceId;

  useEffect(() => {
    if (!user || !workspaceId) return;

    let cancelled = false;
    setLoadingData(true);
    setError('');

    api.listProjects(workspaceId)
      .then((items) => {
        if (cancelled) return;
        setProjects(items);
        setSelectedProjectId((current) =>
          current && items.some((item) => item.id === current)
            ? current
            : items[0]?.id ?? null
        );
      })
      .catch((err: Error) => {
        if (!cancelled) setError(err.message);
      })
      .finally(() => {
        if (!cancelled) setLoadingData(false);
      });

    return () => { cancelled = true; };
  }, [user, workspaceId]);

  useEffect(() => {
    if (!workspaceId || !selectedProjectId || !getToken()) {
      setIssues([]);
      return;
    }

    let cancelled = false;
    api.listIssues(workspaceId, selectedProjectId)
      .then((items) => {
        if (!cancelled) setIssues(items);
      })
      .catch((err: Error) => {
        if (!cancelled) setError(err.message);
      });

    return () => { cancelled = true; };
  }, [workspaceId, selectedProjectId]);

  async function handleAuth(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError('');
    setNotice('');
    setBusy(true);

    try {
      if (mode === 'register') {
        const result = await api.register({
          fullName: fullName.trim(),
          email: email.trim(),
          password,
          workspaceName: workspaceName.trim()
        });
        saveRegistration(result);
        setWorkspace(getStoredWorkspace());
        setWorkspaceInput(String(result.workspaceId));
        setMode('login');
        setPassword('');
        setNotice('Your workspace has been created. Sign in to continue.');
      } else {
        const result = await api.login(email.trim(), password);
        saveLogin(result);
        setUser({
          userId: result.userId,
          fullName: result.fullName,
          email: result.email
        });
        setWorkspace(getStoredWorkspace());
        setWorkspaceInput(getStoredWorkspace() ? String(getStoredWorkspace()!.workspaceId) : '');
        setPassword('');
        setNotice('');
      }
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Something went wrong. Please try again.');
    } finally {
      setBusy(false);
    }
  }

  function handleLogout() {
    clearSession();
    setUser(null);
    setProjects([]);
    setIssues([]);
    setSelectedProjectId(null);
    setError('');
    setNotice('');
    setMode('login');
  }

  function connectWorkspace(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    setError('');
    const id = Number(workspaceInput.trim());

    if (!Number.isSafeInteger(id) || id <= 0) {
      setError('Enter a valid positive workspace ID.');
      return;
    }

    const saved = getStoredWorkspace();
    const nextWorkspace = saved?.workspaceId === id
      ? saved
      : { workspaceId: id, workspaceName: `Workspace ${id}`, role: 'Member' };

    localStorage.setItem('heera_workspace', JSON.stringify(nextWorkspace));
    setWorkspace(nextWorkspace);
  }

  async function handleCreateProject(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!workspaceId) return;
    setError('');
    setBusy(true);

    try {
      const created = await api.createProject(workspaceId, {
        name: projectName.trim(),
        projectKey: projectKey.trim().toUpperCase(),
        description: projectDescription.trim()
      });
      setProjects((items) => [...items, created]);
      setSelectedProjectId(created.id);
      setShowProjectForm(false);
      setProjectName('');
      setProjectKey('');
      setProjectDescription('');
      setNotice(`Project ${created.projectKey} created successfully.`);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not create project.');
    } finally {
      setBusy(false);
    }
  }

  async function handleCreateIssue(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (!workspaceId || !selectedProjectId) return;
    setError('');
    setBusy(true);

    try {
      const created = await api.createIssue(workspaceId, selectedProjectId, {
        summary: summary.trim(),
        description: description.trim() || undefined,
        issueType,
        priority
      });
      setIssues((items) => [...items, created]);
      setShowIssueForm(false);
      setSummary('');
      setDescription('');
      setIssueType('TASK');
      setPriority('MEDIUM');
      setNotice(`${created.issueKey} created successfully.`);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not create issue.');
    } finally {
      setBusy(false);
    }
  }

  function updateProjectName(value: string) {
    setProjectName(value);
    if (!projectKey || projectKey === projectName.toUpperCase().replace(/[^A-Z0-9]/g, '').slice(0, 5)) {
      setProjectKey(value.toUpperCase().replace(/[^A-Z0-9]/g, '').slice(0, 5));
    }
  }

  if (!user) {
    return (
      <div className="auth-page">
        <div className="auth-brand">
          <div className="brand-mark">H</div><span>heera</span><span className="brand-tag">WORK</span>
        </div>
        <div className="auth-layout">
          <section className="auth-story">
            <div className="auth-badge"><Zap size={14} /> Work, made clearer</div>
            <h1>Great work starts<br />with <span>better teamwork.</span></h1>
            <p>Bring projects, people and priorities together in one calm, focused workspace.</p>
            <div className="auth-benefits">
              <div><CheckCircle2 size={18} /><span>Keep projects and tasks organized</span></div>
              <div><CheckCircle2 size={18} /><span>Make progress visible to your team</span></div>
              <div><ShieldCheck size={18} /><span>Workspace access with secure sign-in</span></div>
            </div>
            <div className="auth-art" aria-hidden="true">
              <div className="art-window">
                <div className="art-window-top"><i /><i /><i /><span>Project overview</span></div>
                <div className="art-columns">
                  <div><b>TO DO</b><div className="art-task"><small>HAT-12</small><strong>Plan the next release</strong><em /></div><div className="art-task"><small>HAT-13</small><strong>Review project goals</strong><em /></div></div>
                  <div><b>IN PROGRESS</b><div className="art-task art-highlight"><small>HAT-11</small><strong>Build something great</strong><em /></div></div>
                  <div><b>DONE</b><div className="art-task"><small>HAT-09</small><strong>Set up workspace</strong><em /></div></div>
                </div>
              </div>
            </div>
          </section>

          <section className="auth-card">
            <div className="auth-card-heading">
              <div className="auth-icon"><ShieldCheck size={21} /></div>
              <div className="eyebrow">{mode === 'login' ? 'WELCOME BACK' : 'GET STARTED'}</div>
              <h2>{mode === 'login' ? 'Sign in to Heera' : 'Create your workspace'}</h2>
              <p>{mode === 'login' ? 'Enter your details to continue to your workspace.' : 'Set up your account and your first workspace.'}</p>
            </div>

            {error && <div className="form-alert error" role="alert">{error}</div>}
            {notice && <div className="form-alert success" role="status">{notice}</div>}

            <form className="auth-form" onSubmit={handleAuth}>
              {mode === 'register' && (
                <>
                  <label>Full name<input autoComplete="name" value={fullName} onChange={(e) => setFullName(e.target.value)} placeholder="e.g. Kunal Khare" required maxLength={120} /></label>
                  <label>Workspace name<input value={workspaceName} onChange={(e) => setWorkspaceName(e.target.value)} placeholder="e.g. Acme Projects" required maxLength={120} /></label>
                </>
              )}
              <label>Email address<input type="email" autoComplete="email" value={email} onChange={(e) => setEmail(e.target.value)} placeholder="you@company.com" required maxLength={254} /></label>
              <label>Password<input type="password" autoComplete={mode === 'login' ? 'current-password' : 'new-password'} value={password} onChange={(e) => setPassword(e.target.value)} placeholder="At least 8 characters" required minLength={8} maxLength={72} /></label>
              <button className="primary-button auth-submit" disabled={busy} type="submit">
                {busy ? 'Please wait…' : mode === 'login' ? 'Sign in' : 'Create workspace'}
                {!busy && <ArrowRight size={16} />}
              </button>
            </form>

            <div className="auth-switch">
              {mode === 'login' ? "Don't have an account?" : 'Already have an account?'}
              <button type="button" onClick={() => { setMode(mode === 'login' ? 'register' : 'login'); setError(''); setNotice(''); }}>
                {mode === 'login' ? 'Create account' : 'Sign in'}
              </button>
            </div>
            <div className="auth-security"><ShieldCheck size={14} /> Your workspace is protected by secure authentication.</div>
          </section>
        </div>
        <footer className="auth-footer">Heera · A clearer way to move work forward <span>Built for teams</span></footer>
      </div>
    );
  }

  const selectedProject = projects.find((project) => project.id === selectedProjectId);
  const openCount = issues.filter((issue) => issue.status !== 'DONE' && issue.status !== 'CLOSED').length;

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand"><div className="brand-mark">H</div><span>heera</span><span className="brand-tag">WORK</span></div>
        <div className="workspace-label">WORKSPACE</div>
        <div className="workspace-switch">
          <span className="workspace-avatar">H</span>
          <span><strong>{workspace?.workspaceName ?? 'Choose workspace'}</strong><small>{workspace?.role ?? 'Workspace access'}</small></span>
          <ChevronDown size={14} className="chevron" />
        </div>
        <div className="nav-label">WORKSPACE</div>
        <nav>
          <button className="nav-item active"><LayoutDashboard size={18}/><span>Overview</span></button>
          <button className="nav-item" onClick={() => document.getElementById('issues-section')?.scrollIntoView({ behavior: 'smooth' })}><ListTodo size={18}/><span>Issues</span></button>
          <button className="nav-item" onClick={() => document.getElementById('projects-section')?.scrollIntoView({ behavior: 'smooth' })}><FolderKanban size={18}/><span>Projects</span></button>
          <button className="nav-item" onClick={() => setNotice('Team management is planned for a future milestone.')}><Users size={18}/><span>Teams</span></button>
        </nav>
        <div className="nav-label space-top">MANAGE</div>
        <button className="nav-item" onClick={() => setNotice('Workspace settings will be added in a future milestone.')}><Settings size={18}/><span>Settings</span></button>
        <div className="sidebar-bottom">
          <div className="avatar">{user.fullName.charAt(0).toUpperCase()}</div>
          <div className="sidebar-user"><strong>{user.fullName}</strong><small>{user.email}</small></div>
          <button className="icon-button logout-button" onClick={handleLogout} title="Sign out" aria-label="Sign out"><LogOut size={16}/></button>
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <div className="breadcrumbs">Workspace <span>/</span> <strong>Overview</strong></div>
          <div className="top-actions">
            <button className="icon-button" aria-label="Search" onClick={() => document.getElementById('issue-search')?.focus()}><Search size={18}/></button>
            <button className="icon-button" aria-label="Notifications" onClick={() => setNotice('You are all caught up. Notifications are coming soon.')}><Bell size={18}/></button>
            <div className="avatar">{user.fullName.charAt(0).toUpperCase()}</div>
          </div>
        </header>

        <section className="page-content">
          <div className="welcome-row">
            <div><div className="eyebrow">YOUR WORKSPACE</div><h1>Good to have you back, {user.fullName.split(' ')[0]}.</h1><p className="muted">A clear view of your projects, priorities and progress.</p></div>
            <button className="primary-button" onClick={() => { setShowProjectForm(true); setError(''); }}><Plus size={16}/> Create project</button>
          </div>

          {error && <div className="form-alert error dashboard-alert" role="alert">{error}<button onClick={() => setError('')} aria-label="Dismiss"><X size={15}/></button></div>}
          {notice && <div className="form-alert success dashboard-alert" role="status">{notice}<button onClick={() => setNotice('')} aria-label="Dismiss"><X size={15}/></button></div>}

          {!workspace && (
            <section className="panel workspace-connect">
              <div className="auth-icon"><FolderKanban size={21}/></div>
              <div><h2>Connect your workspace</h2><p className="muted">Enter the workspace ID you have access to. A workspace created during registration is saved automatically on this browser.</p></div>
              <form onSubmit={connectWorkspace}><input aria-label="Workspace ID" value={workspaceInput} onChange={(e) => setWorkspaceInput(e.target.value)} placeholder="Workspace ID" inputMode="numeric" required/><button className="primary-button" type="submit">Connect</button></form>
            </section>
          )}

          {workspace && (
            <>
              <div className="api-banner online"><CheckCircle2 size={18}/><div><strong>Signed in successfully</strong><small>Connected as {user.email}. Workspace ID: {workspace.workspaceId}</small></div><span className="api-status">AUTHENTICATED</span></div>
              <div className="section-heading"><div><h2>Workspace overview</h2><p className="muted">Your current project snapshot.</p></div><button className="text-button" onClick={() => { setLoadingData(true); api.listProjects(workspace.workspaceId).then(setProjects).catch((e: Error) => setError(e.message)).finally(() => setLoadingData(false)); }}><RefreshCw size={13}/> Refresh</button></div>
              <div className="stat-grid">
                <div className="stat-card"><div className="stat-top"><span>Projects</span><FolderKanban size={18}/></div><div className="stat-number">{projects.length}</div><div className="stat-foot">Projects in this workspace</div></div>
                <div className="stat-card"><div className="stat-top"><span>Open issues</span><ListTodo size={18}/></div><div className="stat-number">{openCount}</div><div className="stat-foot">Work items to move forward</div></div>
                <div className="stat-card"><div className="stat-top"><span>Completed</span><CheckCircle2 size={18}/></div><div className="stat-number">{issues.filter((issue) => ['DONE', 'CLOSED'].includes(issue.status)).length}</div><div className="stat-foot">Completed work items</div></div>
                <div className="stat-card"><div className="stat-top"><span>Workspace role</span><ShieldCheck size={18}/></div><div className="stat-number stat-role">{workspace.role}</div><div className="stat-foot">Your current access level</div></div>
              </div>

              <section className="panel data-panel" id="projects-section">
                <div className="panel-heading"><div><h2>Projects</h2><p className="muted">Choose a project to view its issues.</p></div><button className="text-button" onClick={() => setShowProjectForm(true)}><Plus size={14}/> New project</button></div>
                {loadingData ? <div className="empty-state"><RefreshCw size={20} className="spin"/><p>Loading projects…</p></div> : projects.length === 0 ? (
                  <div className="empty-state"><FolderKanban size={27}/><strong>Your first project starts here</strong><p>Create a project to organize tasks, bugs and team work.</p><button className="primary-button" onClick={() => setShowProjectForm(true)}><Plus size={15}/> Create your first project</button></div>
                ) : (
                  <div className="project-list">{projects.map((project) => (
                    <button key={project.id} className={`project-item ${selectedProjectId === project.id ? 'selected' : ''}`} onClick={() => setSelectedProjectId(project.id)}>
                      <div className="project-icon"><FolderKanban size={18}/></div><div className="project-copy"><strong>{project.name}</strong><small>{project.description || 'No description added'}</small></div><span className="project-key">{project.projectKey}</span><ArrowRight size={15}/>
                    </button>
                  ))}</div>
                )}
              </section>

              <section className="panel data-panel" id="issues-section">
                <div className="panel-heading"><div><h2>Issues {selectedProject ? <span className="inline-key">{selectedProject.projectKey}</span> : null}</h2><p className="muted">{selectedProject ? `Work items in ${selectedProject.name}.` : 'Select a project to see its issues.'}</p></div><button className="primary-button" disabled={!selectedProjectId} onClick={() => { setShowIssueForm(true); setError(''); }}><Plus size={15}/> Create issue</button></div>
                {selectedProjectId && issues.length > 0 ? (
                  <div className="issue-table-wrap"><table className="issue-table"><thead><tr><th>Issue</th><th>Summary</th><th>Type</th><th>Priority</th><th>Status</th></tr></thead><tbody>{issues.map((issue) => (
                    <tr key={issue.id}><td><span className="issue-key">{issue.issueKey}</span></td><td><strong>{issue.summary}</strong></td><td><span className="type-cell">{issue.issueType === 'BUG' ? <Bug size={14}/> : <ListTodo size={14}/>} {issue.issueType}</span></td><td><span className={`priority priority-${issue.priority.toLowerCase()}`}>{issue.priority}</span></td><td><span className={`status status-${issue.status.toLowerCase().replace(/[^a-z0-9]+/g, '-')}`}>{issue.status.replace(/_/g, ' ')}</span></td></tr>
                  ))}</tbody></table></div>
                ) : (
                  <div className="empty-state"><ListTodo size={27}/><strong>{selectedProjectId ? 'No issues yet' : 'Select a project first'}</strong><p>{selectedProjectId ? 'Add a task, bug or story to get the work moving.' : 'Choose a project above to view and create issues.'}</p>{selectedProjectId && <button className="primary-button" onClick={() => setShowIssueForm(true)}><Plus size={15}/> Create first issue</button>}</div>
                )}
              </section>
            </>
          )}
          <footer className="page-footer">Heera · Work management, built step by step <span>Foundation milestone</span></footer>
        </section>
      </main>

      {showProjectForm && (
        <div className="modal-backdrop" role="presentation" onMouseDown={(e) => { if (e.target === e.currentTarget) setShowProjectForm(false); }}>
          <section className="modal-card" role="dialog" aria-modal="true" aria-labelledby="project-modal-title">
            <div className="modal-heading"><div><div className="eyebrow">PROJECT SETUP</div><h2 id="project-modal-title">Create a project</h2><p className="muted">Give your team a place to organize work.</p></div><button className="icon-button" onClick={() => setShowProjectForm(false)} aria-label="Close"><X size={18}/></button></div>
            <form className="modal-form" onSubmit={handleCreateProject}>
              <label>Project name<input value={projectName} onChange={(e) => updateProjectName(e.target.value)} placeholder="e.g. Website redesign" required maxLength={120}/></label>
              <label>Project key<input value={projectKey} onChange={(e) => setProjectKey(e.target.value.toUpperCase().replace(/[^A-Z0-9]/g, ''))} placeholder="e.g. WEB" required maxLength={10}/><small>Issue keys will look like {projectKey || 'WEB'}-1, {projectKey || 'WEB'}-2, and so on.</small></label>
              <label>Description <span className="optional-label">Optional</span><textarea value={projectDescription} onChange={(e) => setProjectDescription(e.target.value)} placeholder="What is this project about?" rows={3}/></label>
              <div className="modal-actions"><button type="button" className="secondary-button" onClick={() => setShowProjectForm(false)}>Cancel</button><button className="primary-button" type="submit" disabled={busy || !workspaceId}>{busy ? 'Creating…' : 'Create project'} <ArrowRight size={15}/></button></div>
            </form>
          </section>
        </div>
      )}

      {showIssueForm && (
        <div className="modal-backdrop" role="presentation" onMouseDown={(e) => { if (e.target === e.currentTarget) setShowIssueForm(false); }}>
          <section className="modal-card" role="dialog" aria-modal="true" aria-labelledby="issue-modal-title">
            <div className="modal-heading"><div><div className="eyebrow">NEW WORK ITEM</div><h2 id="issue-modal-title">Create an issue</h2><p className="muted">Add a clear task for your project.</p></div><button className="icon-button" onClick={() => setShowIssueForm(false)} aria-label="Close"><X size={18}/></button></div>
            <form className="modal-form" onSubmit={handleCreateIssue}>
              <label>Summary<input value={summary} onChange={(e) => setSummary(e.target.value)} placeholder="What needs to be done?" required maxLength={255}/></label>
              <label>Description <span className="optional-label">Optional</span><textarea value={description} onChange={(e) => setDescription(e.target.value)} placeholder="Add details, context or acceptance criteria…" rows={4} maxLength={10000}/></label>
              <div className="form-two-col"><label>Issue type<select value={issueType} onChange={(e) => setIssueType(e.target.value as Issue['issueType'])}><option value="TASK">Task</option><option value="BUG">Bug</option><option value="STORY">Story</option><option value="EPIC">Epic</option></select></label><label>Priority<select value={priority} onChange={(e) => setPriority(e.target.value as Issue['priority'])}><option value="LOW">Low</option><option value="MEDIUM">Medium</option><option value="HIGH">High</option><option value="CRITICAL">Critical</option></select></label></div>
              <div className="modal-actions"><button type="button" className="secondary-button" onClick={() => setShowIssueForm(false)}>Cancel</button><button className="primary-button" type="submit" disabled={busy || !selectedProjectId}>{busy ? 'Creating…' : 'Create issue'} <ArrowRight size={15}/></button></div>
            </form>
          </section>
        </div>
      )}
    </div>
  );
}

export default App;
