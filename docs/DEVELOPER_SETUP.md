# Heera — Developer Setup Guide

This guide explains how to set up Heera on a Windows development computer.

## 1. Project Overview

Heera is a Jira-like project management platform.

| Component | Technology | Local address |
|---|---|---|
| Frontend | React, TypeScript, Vite | http://localhost:5173 |
| Backend | Java 21, Spring Boot | http://localhost:8080 |
| Database | XAMPP MySQL/MariaDB | localhost:3306 |
| Backend build | Maven Wrapper | `backend\mvnw.cmd` |

The current database is MySQL/MariaDB through XAMPP. PostgreSQL is reserved for a possible future migration.

## 2. Required Software

Install the following on your Windows computer:

- Git, when the team repository is made available.
- Java Development Kit (JDK) 21.
- Node.js with npm.
- XAMPP with MySQL/MariaDB.
- Visual Studio Code or another Java/React-compatible editor.

Maven does not need to be installed globally. Use the Maven Wrapper included in the backend.

Verify Java and Node.js:

```powershell
java -version
node --version
npm.cmd --version
```

Verify XAMPP MySQL is running from the XAMPP Control Panel.

## 3. Open the Project

After receiving the approved project files or repository, open PowerShell in the project root.

Example local path:

```powershell
cd C:\xampp\htdocs\kunalkhare21\Heera
```

The project should contain `backend`, `frontend`, and `docs` directories.

## 4. Configure MySQL/MariaDB

1. Open the XAMPP Control Panel.
2. Start MySQL.
3. Open phpMyAdmin at http://localhost/phpmyadmin.
4. Confirm that the database named `heera` exists.

If the database does not exist, create it using phpMyAdmin or run the following SQL in phpMyAdmin:

```sql
CREATE DATABASE IF NOT EXISTS heera;
```

Do not drop, reset, or overwrite an existing database. Existing development data must be preserved.

The default local configuration expects:

- Database: `heera`
- Host: `localhost`
- Port: `3306`
- Username: `root`
- Password: blank by default

These are defaults only. If your local XAMPP account uses a different username or password, configure the matching values locally.

Flyway applies versioned database migrations when the backend starts. Do not manually recreate tables that are managed by Flyway.

## 5. Configure Backend Environment Variables

Open a new PowerShell terminal and enter the backend directory:

```powershell
cd C:\xampp\htdocs\kunalkhare21\Heera\backend
```

Set your local database credentials in this terminal. Adjust the values to match your own XAMPP configuration:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/heera?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = ""
```

Generate a private JWT secret for your own development session:

```powershell
$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$env:JWT_SECRET = [Convert]::ToBase64String($bytes)
Remove-Variable bytes
```

Keep this secret private. Do not commit it, paste it into chat, or share it with other developers. Each developer should generate their own local secret.

These environment variables apply to this PowerShell session. Keep this terminal open while running the backend.

## 6. Run Backend Tests

From the `backend` directory:

```powershell
.\mvnw.cmd test
```

Wait for `BUILD SUCCESS`. Review any test failures before proceeding.

To compile the backend without running tests:

```powershell
.\mvnw.cmd compile
```

## 7. Start the Backend

In the same backend terminal, after configuring the environment variables:

```powershell
.\mvnw.cmd spring-boot:run
```

Wait for Spring Boot to finish starting. Keep this terminal open.

The backend normally runs at:

http://localhost:8080

### Check backend health

Open the following URL in a browser:

http://localhost:8080/api/health

Expected response:

```json
{
  "application": "Heera",
  "status": "UP"
}
```

The backend may fail to start if MySQL is stopped, the database credentials are incorrect, or the JWT secret is missing or invalid. Check the terminal output for the specific error.

## 8. Install and Start the Frontend

Open a second PowerShell terminal:

```powershell
cd C:\xampp\htdocs\kunalkhare21\Heera\frontend
```

Install the exact dependency versions recorded in the lockfile:

```powershell
npm.cmd ci
```

If installation succeeds, start the development server:

```powershell
npm.cmd run dev
```

Keep this terminal open.

Open the URL printed by Vite, normally:

http://localhost:5173

If `npm ci` reports a lockfile or dependency mismatch, stop and report the error. Do not delete the lockfile or replace it with a newly generated one without coordinating with the project lead.

## 9. Build the Frontend

To verify that the frontend compiles for production:

```powershell
npm.cmd run build
```

A successful build should finish without TypeScript or Vite errors.

## 10. Authentication and Local Security

- Register or log in using the available Heera authentication screens or API endpoints.
- Passwords are hashed by the backend; never store plain-text passwords in source files.
- JWT secrets and database passwords must remain local.
- Never commit `.env` files, passwords, tokens, or other secrets.
- Do not disable authentication to work around an API error.
- Do not run destructive database commands against a database containing important data.

## 11. Common Problems

### Java is not recognized

Install JDK 21 and verify that `java -version` works in a new terminal.

### MySQL connection fails

Check that MySQL is running in XAMPP and that the database name, username, password, and port are correct.

### Backend reports a missing JWT secret

Generate `JWT_SECRET` in the same PowerShell session used to start the backend.

### Port 8080 or 5173 is already in use

Check whether another backend or frontend process is already running before stopping anything.

### Frontend dependencies fail to install

Check Node.js/npm versions and the error output. Preserve `package-lock.json` and coordinate any dependency changes with the project lead.

### Database migration fails

Stop and share the relevant error with the project lead. Do not delete migration history, drop tables, or reset the database as a quick fix.

## 12. Before Reporting Setup Complete

- [ ] Java 21 is available.
- [ ] XAMPP MySQL/MariaDB is running.
- [ ] The `heera` database is configured.
- [ ] A private local JWT secret is configured.
- [ ] Backend tests pass.
- [ ] Backend starts successfully.
- [ ] `/api/health` reports `UP`.
- [ ] Frontend dependencies install with `npm.cmd ci`.
- [ ] Frontend starts at the Vite development URL.
- [ ] Frontend production build succeeds.

## 13. Team Coordination

Follow the team's agreed testing, contribution, and review process before sharing changes.

Do not initialize a new Git repository, create a remote, or push project code until the project lead authorizes that setup.

When reporting a problem, include the command run, the relevant error message, and the steps needed to reproduce it. Redact credentials and tokens from logs before sharing them.
