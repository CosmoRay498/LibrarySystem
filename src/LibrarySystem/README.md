# LibrarySystem

## Project Overview
- Template: Eclipse Web App
- Frontend: JSP
- Java version: openjdk version "17.0.21.1" 2026-11-17
- Tomcat version: 9.0.124
- Node version: not installed
- NPM version: not installed
- Platform: win32

## Quick Setup
1. Build the project with Maven/Gradle
2. Run the app with mvn spring-boot:run or Tomcat workflow
3. Open browser at http://localhost:8080

## Project layout
- backend: src/main/java, src/main/resources
- web: src/main/webapp
- frontend: frontend/

## More information
This template includes best-practice directories and initial code snippets.


## Persistent student and administrator accounts

The web application now loads registered accounts from a JSON account store at startup and writes changes when an account is registered or its profile, password, or status is updated. Student and administrator records share this account store, while each browser uses its own servlet HTTP session so users can remain signed in to their respective dashboards at the same time.

### Account store location

- Tomcat deployment: `$CATALINA_BASE/library-system-data/accounts.json`
- Local/non-Tomcat run: `$HOME/library-system-data/accounts.json`

You can override the location with the JVM property `-Dlibrary.account.store=/absolute/path/accounts.json` or the environment variable `LIBRARY_ACCOUNT_STORE`. The configured path should point to a directory writable only by the application service account. Back up this file securely; it contains account details and password hashes.

This file-backed store is intended for a single application server instance. For multi-server deployments, use a shared transactional database (such as MySQL or PostgreSQL) instead. The current legacy password-hash format should also be migrated to BCrypt or Argon2 before production use.
