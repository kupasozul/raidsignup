# WoW Raid Signup

Raid signup MVP built with Java 21, Spring Boot, H2, React 19, and Vite.

## Features

- Player registration and JWT login
- Admin raid creation, editing, and deletion
- Role-based signup capacity for tanks, healers, and DPS
- Signup cancellation, admin review, and roster display
- Past raids are closed to new signups

## Requirements

- Java 21
- Node.js 20 or newer with npm

## Run locally

Start the backend from the repository root in PowerShell. Configure the admin account and replace the JWT secret with a private random value of at least 32 bytes:

```powershell
$env:RAID_ADMIN_USERNAME = "raidadmin"
$env:RAID_ADMIN_PASSWORD = "change-this-password"
$env:JWT_SECRET = "replace-with-a-private-random-secret-of-at-least-32-bytes"
.\mvnw.cmd spring-boot:run
```

In a second terminal, start the frontend:

```powershell
cd frontend
npm ci
npm run dev
```

Open http://localhost:5173. Vite forwards `/auth` and `/api` requests to the backend on port 8080. Register a player account in the UI; the configured admin account is created when the backend starts.

## Tests and build

Run backend tests from the repository root:

```powershell
.\mvnw.cmd test
```

Build the frontend from the `frontend` directory:

```powershell
npm run build
```

## Local database

The app uses an in-memory H2 database. Data is cleared when the backend stops. The H2 console is available at http://localhost:8080/h2-console with JDBC URL `jdbc:h2:mem:raiddb`, username `sa`, and an empty password. Use the console only for local development.
