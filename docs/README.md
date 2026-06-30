# Marathon Runner Portal

This project is a console-only Java application that models the user stories for registration, login, race management, training logs, forum moderation, analytics, and exports using an in-memory singleton data store.

## Architecture

The application uses a layered structure:

- `src/Main.java` starts the app and seeds sample data.
- `src/database/DataStore.java` is the central singleton that stores all in-memory state.
- `src/repository/*` exposes data access methods for the store.
- `src/service/*` contains business rules and console use cases.
- `src/validation/*` enforces input and domain rules.
- `src/util/*` holds date, password, file, and export helpers.
- `src/menu/*` contains the console menus for admins and runners.
- `src/model/*` defines the domain objects.
- `src/exception/*` defines application-specific errors with HTTP-like status codes for console display.

## Singleton Pattern

The singleton pattern is used in the store, repositories, services, and utilities that should have exactly one shared instance. That gives the console app one source of truth for users, races, registrations, logs, posts, sessions, and audit history.

## Component Breakdown

### Main entry point

`Main.java` boots the app, seeds the sample data, and opens the main menu.

### Domain models

- `User` stores common account fields, audit timestamps, status, points, lock state, ban state, and profile flags.
- `Runner` and `Admin` are role-specific user types.
- `Race` stores race details, status, capacity, registration state, and the last modified timestamp.
- `Registration` stores a link between a runner and a race, plus any points charged during late registration.
- `TrainingLog` stores date, distance, duration, moderation flags, and edit metadata.
- `ForumPost` stores content and moderation state.
- `Analytics` stores the dashboard lines that are printed or exported.

### Repositories

The repository classes are thin wrappers around the singleton store. They provide find, save, and filter operations for users, races, registrations, training logs, and forum posts.

### Services

- `UserService` handles registration, email verification, and profile editing.
- `AuthenticationService` handles login, failed-attempt tracking, lockout, and 1-hour session tracking.
- `RaceService` handles race creation, editing, deactivation, listing, closure, and weather cancellation.
- `RegistrationService` handles race registration validation, points penalties, and refunds.
- `TrainingLogService` handles log creation, editing, recency, and dashboard summaries.
- `ForumService` handles post submission, moderation, approval, cleanup, and temporary bans.
- `AnalyticsService` generates admin dashboard metrics and inactivity flags.
- `ExportService` writes CSV exports and a text-based PDF-style report artifact.
- `EmailService` simulates verification email retries up to three attempts.
- `SchedulerService` runs maintenance tasks like registration closure, old-post cleanup, and inactivity checks.

### Validation

The validators apply the business rules from the user stories:

- email uniqueness, allowed domains, password strength, and age checks
- race timing, future-date rules, and unique name-per-year validation
- registration timing, capacity, training-log count, and same-day restrictions
- training log date, distance, pace, duplication, and edit-window checks
- forum content checks for banned words and links

### Menus

- `MainMenu` exposes registration, verification, login, open race listing, and maintenance jobs.
- `AdminMenu` exposes analytics, race management, moderation, exports, and scheduler actions.
- `RunnerMenu` exposes profile viewing, race browsing, registration, training logs, forum posting, and past races.

## Business Rules Covered

This console implementation covers the requested rules through validation and service logic, including:

- unique email accounts
- password length and special-character checks
- email verification before login
- age restrictions
- account status and creation timestamp display
- runner points credits
- failed login lockout after five attempts
- session inactivity expiry
- race filters and registration closure windows
- training-log validation and edit constraints
- forum moderation workflow and temporary bans
- admin analytics and export controls
- audit logging for failed logins and admin actions

## File-Based Outputs

The app writes audit logs and export files into the `data/` and `exports/` folders. This is file-based storage, not a database.

## Running the App

Compile all Java files under `src/` and run `Main`. The app is designed to run entirely in the console.

## Notes

Because the project avoids third-party libraries, the export layer is intentionally simple and uses CSV plus a text report artifact instead of a binary PDF generator.
