# Heera — Team Contribution and Testing Guide

## 1. Purpose

This guide defines how the Heera development team plans work, implements features, tests changes, reviews code, and protects the project.

The goal is a professional, collaborative workflow suitable for a growing software team.

The team currently consists of the project lead and four additional developers.

## 2. Team Principles

1. Keep the existing application working while adding features.
2. Prefer small, reviewable changes over unrelated large changes.
3. Test changes before reporting them as complete.
4. Protect existing database records and migration history.
5. Never commit passwords, JWT secrets, tokens, or personal credentials.
6. Document important implementation decisions.
7. Raise blockers early rather than silently working around them.
8. Any developer may contribute to backend, frontend, database, testing, or documentation when appropriately prepared for the task.

## 3. Roles and Responsibilities

### Project Lead

The project lead coordinates priorities, confirms requirements, reviews important design decisions, manages release readiness, and authorizes repository setup.

Responsibilities include:

- Maintain the product backlog and development priorities.
- Clarify acceptance criteria.
- Coordinate work that touches multiple modules.
- Review changes according to their risk and scope.
- Approve repository, branch-protection, and release policies.
- Protect shared database data and application stability.
- Decide when features are ready for integration or release.

The project lead may authorize other developers to commit or merge changes when appropriate.

### Developers

Developers may work across any part of the application, including:

- React and TypeScript frontend.
- Java and Spring Boot backend.
- REST APIs and authentication.
- Database schema and Flyway migrations.
- Unit and integration tests.
- Build configuration and developer documentation.

Each task should have a clear owner, even when multiple people collaborate.

### Flexible task ownership

Do not permanently assign each person to only one technical layer. Assign work based on the task, skills, availability, and project priorities.

When a task affects multiple layers, coordinate API contracts, database changes, validation, and testing with the other developers involved.

## 4. Task Planning

Before starting a task, identify:

- Problem or feature being addressed.
- Expected behavior and acceptance criteria.
- Relevant frontend, backend, database, or test files.
- Dependencies on other work.
- Data migration or security risks.
- How the change will be verified.

A task is not complete merely because the code compiles. It should meet its acceptance criteria and have appropriate test evidence.

## 5. Git and Repository Workflow

This section applies after the project lead authorizes Git initialization and remote repository setup.

Do not independently create a remote repository, initialize a competing repository, or push code before authorization.

### Suggested workflow after authorization

1. Start from the agreed shared branch and ensure the local working tree is understood.
2. Create a task-specific branch using the team's agreed naming convention.
3. Make focused changes related to the assigned task.
4. Run the relevant tests and builds.
5. Review the changes for accidental files, secrets, unrelated modifications, and destructive operations.
6. Commit only the intended changes.
7. Push the branch when authorized by the repository policy.
8. Open a pull request or follow the team's approved review process.
9. Address review feedback and rerun relevant checks.
10. Merge only according to the permissions and approval rules established by the project lead.

### Suggested branch names

- `feature/short-feature-name`
- `fix/short-bug-name`
- `test/short-test-name`
- `docs/short-documentation-name`

These are proposed conventions, not active repository configuration.

### Commit message examples

- `feat: add issue filtering`
- `fix: validate project key`
- `test: cover workspace permissions`
- `docs: update developer setup`

Keep commits focused and explain what changed.

## 6. Testing Requirements

### Backend

From the `backend` directory, run:

```powershell
.\mvnw.cmd test
```

For a compilation check:

```powershell
.\mvnw.cmd compile
```

Check that:

- Tests pass.
- API request validation behaves correctly.
- Authentication and authorization are enforced.
- Error responses are handled appropriately.
- Database changes are compatible with existing migrations.
- Logs do not expose passwords, tokens, or other secrets.

### Frontend

From the `frontend` directory, run:

```powershell
npm.cmd run build
```

When dependencies need to be installed from the committed lockfile:

```powershell
npm.cmd ci
```

Check that:

- The application builds without TypeScript or Vite errors.
- Forms validate input appropriately.
- Loading, empty, success, and error states are handled.
- API calls use the expected request and response formats.
- Existing screens and navigation still work.
- Browser console errors and obvious layout regressions are addressed.

### API and integration checks

For API-related work, verify the relevant endpoints with the application's UI or an approved API client.

Check:

- Correct status codes and response bodies.
- Authentication and permissions.
- Invalid and missing inputs.
- Not-found and conflict cases where applicable.
- Data persistence.
- Access boundaries between workspaces.

Do not test destructive scenarios against important shared data.

### Test evidence

When reporting a completed task, include:

- What was changed.
- Tests or checks performed.
- Results and any known limitations.
- Relevant screenshots or sanitized logs, where useful.
- Follow-up work that remains.

Never include passwords, JWTs, or private credentials in evidence.

## 7. Database and Migration Safety

The active development database is XAMPP MySQL/MariaDB.

PostgreSQL is only a possible future migration target.

Rules:

1. Do not drop or reset the shared development database.
2. Do not delete Flyway migration history.
3. Do not edit an already-applied migration to change an existing database.
4. For schema changes, propose a new sequential Flyway migration.
5. Review migrations for data loss, locks, constraints, and compatibility.
6. Preserve existing workspace, project, issue, and user data.
7. Test migrations against a disposable local database or approved test environment when practical.
8. Do not copy production or private user data into test fixtures.
9. Coordinate changes to shared seed data and database assumptions.
10. Stop and ask for review before running destructive SQL.

Never use `DROP DATABASE`, broad `DELETE` statements, or schema-reset commands as a quick fix.

## 8. API and Frontend/Backend Coordination

When a feature crosses the frontend and backend:

- Agree on endpoint paths and HTTP methods.
- Define request and response fields.
- Confirm validation and error formats.
- Confirm which operations require authentication.
- Confirm role and workspace permissions.
- Coordinate frontend integration with backend readiness.
- Update tests and documentation when contracts change.

Avoid independently changing an API response that another part of the application already consumes.

## 9. Security Requirements

- Never commit `.env` files or real secrets.
- Use a separate local JWT secret for each development environment.
- Never share passwords or access tokens in screenshots, logs, or messages.
- Keep password hashing and authorization checks on the backend.
- Do not rely only on frontend checks to enforce permissions.
- Validate incoming API data.
- Avoid logging sensitive request bodies or authentication headers.
- Report suspected credential exposure promptly and rotate affected credentials.
- Review dependency updates for compatibility and security implications.

## 10. Code Quality

- Follow the existing structure and naming conventions.
- Keep methods and components focused.
- Avoid duplicate implementations when a shared utility is appropriate.
- Remove temporary debugging code before submitting changes.
- Do not commit generated build outputs or local IDE state unless explicitly required.
- Add or update tests when changing behavior.
- Update documentation when setup or workflows change.
- Do not silently remove working functionality to make a new feature easier.

## 11. Bug Reporting

A useful bug report should include:

- Short title.
- Environment and relevant application version.
- Steps to reproduce.
- Expected behavior.
- Actual behavior.
- Frequency and impact.
- Relevant sanitized error messages or screenshots.
- Whether the issue blocks other work.

Do not attach credentials, authentication tokens, or sensitive user information.

## 12. Code Review Checklist

Before approving a change, check:

- [ ] The change matches the task and acceptance criteria.
- [ ] No unrelated files or accidental generated artifacts are included.
- [ ] No secrets or credentials are present.
- [ ] Backend tests pass when applicable.
- [ ] Frontend build passes when applicable.
- [ ] Validation and authorization are correct.
- [ ] Existing functionality remains intact.
- [ ] Database migrations are safe and forward-compatible.
- [ ] Error handling and logging are appropriate.
- [ ] Documentation is updated when necessary.

For security-sensitive, permission-related, or data-changing work, require more careful review than for a small documentation-only change.

## 13. Definition of Done

A task can be reported as complete when:

1. The agreed requirements are implemented.
2. Relevant tests and builds pass.
3. Existing functionality has been checked where affected.
4. Database changes are reviewed and safe.
5. No secrets or unintended files are included.
6. Known limitations are documented.
7. Required review and approval steps are complete.
8. The task status and test evidence are updated.

If any requirement is not met, report the task as partially complete and identify the remaining work.

## 14. Communication

Keep updates concise and factual. A useful update contains:

- Completed work.
- Current testing status.
- Bugs or blockers.
- Next planned action.
- Any decision needed from the project lead.

Raise cross-module conflicts early. Do not overwrite another developer's changes without coordination.

## 15. Initial Team Onboarding Checklist

Before a developer starts contributing:

- [ ] Read `DEVELOPER_SETUP.md`.
- [ ] Read `DEPENDENCY_INVENTORY.md`.
- [ ] Read this contribution and testing guide.
- [ ] Install compatible Java, Node.js, and XAMPP versions.
- [ ] Configure a local database without deleting existing data.
- [ ] Generate a private local JWT secret.
- [ ] Run backend tests.
- [ ] Run the frontend production build.
- [ ] Verify the backend health endpoint.
- [ ] Confirm the agreed repository and branch workflow with the project lead.

Repository access, remote setup, and commit permissions must follow the project lead's explicit authorization.

## 16. Review and Change Control

This guide is the proposed starting workflow for the Heera team. The project lead may revise it as the team, architecture, testing coverage, and release process evolve.

Changes affecting security, authentication, database integrity, shared API contracts, or release configuration should be reviewed with particular care.
