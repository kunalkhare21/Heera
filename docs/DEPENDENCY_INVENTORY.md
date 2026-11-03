# Heera — Complete Dependency Inventory

This document records the main application dependencies and development tools for Heera. Declared versions and resolved versions are identified separately where relevant.

## 1. Technology Overview

| Area | Technology | Version / configuration |
|---|---|---|
| Backend language | Java | JDK 21 |
| Backend framework | Spring Boot | 3.5.6 |
| Backend build | Maven Wrapper | Maven 3.10.0, Wrapper 3.3.4 |
| Frontend framework | React | 19.3.1 resolved |
| Frontend language | TypeScript | 5.8.3 resolved |
| Frontend bundler/dev server | Vite | 7.3.7 resolved |
| Current database | MySQL/MariaDB through XAMPP | Local configuration |
| Database migrations | Flyway | Managed by Maven dependencies |
| API authentication | Spring Security and JJWT | JJWT 0.12.6 |
| Backend API port | HTTP | 8080 |
| Frontend dev port | HTTP | 5173 |

PostgreSQL is included as a runtime driver for a possible future migration. The current local profile uses MySQL/MariaDB.

## 2. Backend Dependencies

The backend Maven project is `com.heera:heera-api:0.0.1-SNAPSHOT`, managed by Spring Boot parent `3.5.6`.

| Dependency | Version | Scope / purpose |
|---|---|---|
| `spring-boot-starter-web` | Managed by Spring Boot 3.5.6 | REST controllers and HTTP APIs |
| `spring-boot-starter-validation` | Managed by Spring Boot 3.5.6 | Request validation |
| `spring-boot-starter-data-jpa` | Managed by Spring Boot 3.5.6 | Persistence and ORM |
| `spring-boot-starter-security` | Managed by Spring Boot 3.5.6 | Authentication and authorization |
| `io.jsonwebtoken:jjwt-api` | 0.12.6 | JWT API |
| `io.jsonwebtoken:jjwt-impl` | 0.12.6 | JWT implementation, runtime |
| `io.jsonwebtoken:jjwt-jackson` | 0.12.6 | JWT JSON serialization, runtime |
| `spring-boot-starter-actuator` | Managed by Spring Boot 3.5.6 | Application health and operational endpoints |
| `org.flywaydb:flyway-core` | Managed by Maven dependency management | Database migration engine |
| `org.flywaydb:flyway-mysql` | Managed by Maven dependency management | Flyway MySQL support |
| `com.mysql:mysql-connector-j` | 9.4.0 resolved | MySQL JDBC driver, runtime |
| `org.postgresql:postgresql` | 42.7.7 resolved | PostgreSQL JDBC driver, runtime; future migration option |
| `spring-boot-starter-test` | Managed by Spring Boot 3.5.6 | Backend testing |
| `spring-security-test` | Managed by Spring Boot dependency management | Security testing |
| `spring-boot-maven-plugin` | Managed by Spring Boot parent | Spring Boot build/run integration |

The exact resolved versions of dependencies managed by Spring Boot can be checked with Maven's dependency tree.

### Backend build commands

Run these from `backend`:

```powershell
.\mvnw.cmd test
.\mvnw.cmd compile
.\mvnw.cmd dependency:tree
```

Use the Maven Wrapper rather than requiring every developer to install Maven globally.

## 3. Frontend Dependencies

Source of declared ranges: `frontend/package.json`.

Source of resolved versions: `frontend/package-lock.json`, lockfile version 3.

### Runtime dependencies

| Package | Declared version range | Resolved version | Purpose |
|---|---|---|---|
| `react` | `^19.1.0` | 19.3.1 | UI component framework |
| `react-dom` | `^19.1.0` | 19.3.1 | React DOM rendering |
| `lucide-react` | `^0.468.0` | 0.468.0 | Icon components |

### Development dependencies

| Package | Declared version range | Resolved version | Purpose |
|---|---|---|---|
| `@vitejs/plugin-react` | `^5.0.0` | 5.2.0 | React integration for Vite |
| `@types/react` | `^19.1.0` | 19.3.0 | React TypeScript definitions |
| `@types/react-dom` | `^19.1.0` | 19.3.0 | React DOM TypeScript definitions |
| `typescript` | `~5.8.3` | 5.8.3 | Type checking and compilation |
| `vite` | `^7.1.0` | 7.3.7 | Development server and production bundler |

Use `npm.cmd ci` to install the locked dependency tree. Do not casually edit or regenerate the lockfile when working on unrelated features.

### Frontend scripts

Run these commands from `frontend`:

```powershell
npm.cmd ci
npm.cmd run dev
npm.cmd run build
npm.cmd run preview
```

- `dev`: starts the Vite development server.
- `build`: runs TypeScript project builds and creates a production frontend bundle.
- `preview`: serves the production build locally for preview.

## 4. Build and Development Tools

| Tool | Current verified version / setting | Use |
|---|---|---|
| Java | 21.0.12.1, Eclipse Adoptium | Compile and run the backend |
| Maven Wrapper | 3.3.4 | Download and invoke the configured Maven distribution |
| Maven distribution | 3.10.0 | Backend dependency resolution and builds |
| Node.js | 24.18.0 | Frontend JavaScript runtime |
| npm | 11.16.0 | Frontend package management |
| XAMPP | Local installation | MySQL/MariaDB development database |
| Visual Studio Code | Optional | Code editing |

Team members should use compatible versions and report any version-related failures before changing project configuration.

## 5. Database and Migration Configuration

The active local database configuration uses the MySQL JDBC driver and MySQL dialect. Flyway runs versioned migrations from:

`backend/src/main/resources/db/migration`

Known migration files include:

- `V1__initial_schema.sql`
- `V2__create_users_and_workspaces.sql`
- `V3` — workspace invitations
- `V4` — workspace admin permissions
- `V5` — projects
- `V6` — issues

The exact filenames of migrations V3–V6 should be confirmed against the current repository before editing this list further.

Hibernate uses `ddl-auto=validate`; do not switch it to an automatic schema-creation mode as a workaround for migration problems.

Never delete Flyway history, drop existing tables, or reset a shared development database without explicit approval.

## 6. Authentication and Secrets

The backend uses Spring Security and JJWT 0.12.6.

The local application configuration expects a Base64-encoded JWT secret through `JWT_SECRET`. The JWT service requires at least 32 decoded bytes.

Each developer should generate a separate secret in their local terminal. Do not put real secrets in source code, documentation, logs, screenshots, commits, or shared messages.

Database configuration can be supplied through `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD`. Actual local values must not be recorded in this inventory.

## 7. Dependency Management Rules

1. Preserve `pom.xml`, `package.json`, and `package-lock.json` unless a dependency change is required.
2. Discuss major framework, database-driver, authentication, and build-tool upgrades before applying them.
3. When adding a dependency, document why it is needed and whether it is runtime, development-only, or test-only.
4. Run backend tests after backend dependency changes.
5. Run `npm.cmd run build` after frontend dependency changes.
6. Do not commit generated secrets or local environment files.
7. Prefer reproducible installs: Maven Wrapper for backend builds and `npm.cmd ci` for frontend dependencies.

## 8. Known Build Environment Note

A Maven dependency-tree check completed successfully, but Maven printed a warning about receiving HTTP 401 while retrieving metadata from the Flyway Community DB Support GitHub Packages repository.

This warning did not prevent that dependency-tree command from succeeding. If it later prevents a build or dependency download, report the complete relevant error for investigation. Do not add repository credentials or modify repository configuration without review.

## 9. Verification Record

The following checks have passed in the current development environment:

- Backend Maven Wrapper tests: 9 tests, 0 failures, 0 errors, 0 skipped.
- Frontend production build: successful.
- Backend health endpoint: `GET /api/health` returned status `UP`.
- Maven dependency-tree command for JJWT and database drivers: `BUILD SUCCESS`.

These results describe the verified development environment and should be re-run after relevant code or dependency changes.
