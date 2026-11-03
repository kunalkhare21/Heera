# Heera — Project Management Platform

Heera is a Jira-like project and work-management platform built with React, TypeScript, Java, and Spring Boot.

This repository is the active development project. Keep existing working functionality and database records intact while implementing new features.

## Technology Stack

| Component | Technology |
|---|---|
| Frontend | React, TypeScript, Vite |
| Backend | Java 21, Spring Boot |
| Backend build | Maven Wrapper |
| Database | XAMPP MySQL/MariaDB |
| Persistence | Spring Data JPA / Hibernate |
| Database migrations | Flyway |
| Authentication | Spring Security and JWT |
| Future database option | PostgreSQL |

**Important:** MySQL/MariaDB is the current database. PostgreSQL is only a future migration option.

## Local Application URLs

| Service | URL |
|---|---|
| Frontend | http://localhost:5173 |
| Backend | http://localhost:8080 |
| Backend health | http://localhost:8080/api/health |
| phpMyAdmin | http://localhost/phpmyadmin |

Apache is not required to run the React frontend or Spring Boot backend. Start MySQL in the XAMPP Control Panel.

## Project Structure

```text
Heera/
├── backend/
│   ├── .mvn/
│   ├── mvnw
│   ├── mvnw.cmd
│   ├── pom.xml
│   └── src/
├── frontend/
│   ├── package.json
│   ├── package-lock.json
│   └── src/
├── docs/
│   ├── DEVELOPER_SETUP.md
│   ├── DEPENDENCY_INVENTORY.md
│   └── TEAM_CONTRIBUTION_AND_TESTING.md
├── .gitignore
├── project-structure.txt
└── README.md
```

Generated build output and other local files may exist in addition to this outline.

## Developer Documentation

Before contributing, read these documents:

1. [`Developer Setup Guide`](docs/DEVELOPER_SETUP.md) — software installation, environment configuration, startup, and troubleshooting.
2. [`Dependency Inventory`](docs/DEPENDENCY_INVENTORY.md) — dependencies, versions, and their purposes.
3. [`Team Contribution and Testing Guide`](docs/TEAM_CONTRIBUTION_AND_TESTING.md) — task ownership, testing, review, and database safety.

## Prerequisites

- Windows with PowerShell
- JDK 21
- Node.js and npm
- XAMPP with MySQL/MariaDB
- A compatible code editor

Maven does not need to be installed globally; use the Maven Wrapper included in `backend`.

## Database Setup

1. Start MySQL in XAMPP.
2. Open phpMyAdmin.
3. Confirm the `heera` database exists.

If it does not exist, create it:

```sql
CREATE DATABASE IF NOT EXISTS heera;
```

Do not drop, reset, or recreate an existing database containing development data.

The local profile uses MySQL/MariaDB. Default connection values are configured in:

`backend/src/main/resources/application-local.properties`

The default username is `root` and the default password is blank, but your local XAMPP credentials may differ. Configure the correct values for your environment.

Flyway manages versioned database migrations. Do not delete Flyway history or modify migrations that have already been applied to a database.

## Backend Setup and Startup

Open PowerShell:

```powershell
cd C:\xampp\htdocs\kunalkhare21\Heera\backend
```

Configure the database environment variables to match your local MySQL setup:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/heera?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = ""
```

Generate your own local JWT secret:

```powershell
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
Remove-Variable bytes
```

Keep the secret private. Do not commit or share it. These environment variables apply to the current PowerShell session.

Run backend tests:

```powershell
.\mvnw.cmd test
```

Start the backend:

```powershell
.\mvnw.cmd spring-boot:run
```

Keep this terminal open.

Check the health endpoint:

http://localhost:8080/api/health

The expected response includes application `Heera` and status `UP`.

## Frontend Setup and Startup

Open a second PowerShell terminal:

```powershell
cd C:\xampp\htdocs\kunalkhare21\Heera\frontend
```

Install dependencies from the lockfile:

```powershell
npm.cmd ci
```

Start the development server:

```powershell
npm.cmd run dev
```

Open the URL printed by Vite, normally http://localhost:5173.

To verify a production build:

```powershell
npm.cmd run build
```

Preserve `package-lock.json`. Coordinate dependency changes with the project lead.

## Current Implemented Areas

The project currently includes foundational functionality for:

- Backend health endpoint
- User registration and login with JWT authentication
- Workspace creation and membership foundations
- Workspace invitations and administrative permission foundations
- Project creation and listing
- Issue creation and listing
- Database migrations through Flyway
- React and TypeScript frontend dashboard foundation

Feature availability in the UI and end-to-end behavior may differ by module. Verify a feature with its tests and API or UI before treating it as production-ready.

## Verification Status

The following checks have passed in the current development environment:

- Backend Maven Wrapper tests: 9 tests, 0 failures, 0 errors, 0 skipped.
- Frontend production build: successful.
- Backend health endpoint: returned status `UP`.
- Maven dependency-tree check for JWT and database drivers: `BUILD SUCCESS`.

Run the relevant checks again after making changes.

## Database Migration Strategy

PostgreSQL is a possible future migration target, not the current development database.

Before migrating:

1. Provision a separate PostgreSQL database and user.
2. Review all schema migrations and SQL compatibility.
3. Test data export and import.
4. Validate row counts, relationships, timestamps, and application behavior.
5. Establish a backup and rollback plan.
6. Obtain approval before switching any shared or production environment.

Do not switch the active database profile as an informal workaround for a MySQL issue.

## Team Workflow

The team consists of the project lead and four additional developers. Developers may contribute to frontend, backend, database, testing, or documentation based on task requirements.

Follow the contribution and testing guide. The project lead will authorize repository initialization and remote setup separately.

**Do not initialize Git, create a remote repository, commit, or push until explicitly authorized by the project lead.**

## Reporting Issues

When reporting a problem, include:

- The command or action performed
- Expected and actual behavior
- The relevant error message
- Steps to reproduce
- Tests already attempted

Redact passwords, JWTs, tokens, and other secrets from logs and screenshots before sharing them.
