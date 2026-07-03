# US13 to US16 Rules and Implementation Notes

This document explains the user stories that affect race registration, training logs, forum moderation, and verification email handling in the Marathon Runner Portal project. It is written to help you understand both the intended business rules and how the current code actually implements them.

## Quick Map

| User Story                            | Main Service                           | Main Validator                              | Main Menu Entry                                       |
| ------------------------------------- | -------------------------------------- | ------------------------------------------- | ----------------------------------------------------- |
| US13 - Race Registration Validation   | `src/service/RegistrationService.java` | `src/validation/RegistrationValidator.java` | `src/menu/RunnerMenu.java`                            |
| US14 - Training Log Validation        | `src/service/TrainingLogService.java`  | `src/validation/TrainingLogValidator.java`  | `src/menu/RunnerMenu.java`                            |
| US15 - Forum Moderation Workflow      | `src/service/ForumService.java`        | `src/validation/ForumValidator.java`        | `src/menu/RunnerMenu.java`, `src/menu/AdminMenu.java` |
| US16 - Email Service for Verification | `src/service/EmailService.java`        | `src/service/UserService.java`              | `src/menu/MainMenu.java`                              |

## US13 - Race Registration Validation

### What the user story asks for

As a runner, registration should only succeed when all race rules are satisfied. The important conditions are:

- the runner must have recent training logs
- the race must have available slots
- if the race is close, extra marathon points are deducted

### Where the code enforces it

- `RegistrationValidator.validate(user, race)` checks the eligibility rules before a registration is created.
- `RegistrationService.register(user, race)` handles the late-registration point deduction, saves the registration, increments race capacity usage, and writes audit logs.
- `RunnerMenu` calls the registration service when the user chooses to register for a race.

### Exact rule checks in code

The validator currently blocks registration when:

- the user is null
- the race is null
- the race is inactive, closed for registration, or cancelled
- the race is already full
- the race starts in less than 48 hours
- the runner is already registered for the same race
- the runner has fewer than 5 training logs in the last 30 days
- the runner is already registered for another race on the same day

### Late registration point deduction

`RegistrationService.register(...)` calculates the number of days until the race starts. If the race is within 7 days, the service deducts 50 marathon points and stores that amount in the registration record as `pointsCharged`.

Important detail:

- if the user does not have at least 50 points for the late-registration penalty, the service throws a `ValidationException`
- the point deduction only happens for late registrations within 7 days
- the current implementation does not deduct points for normal registrations outside that window

### Key implementation files

- [src/service/RegistrationService.java](../src/service/RegistrationService.java)
- [src/validation/RegistrationValidator.java](../src/validation/RegistrationValidator.java)
- [src/util/Constants.java](../src/util/Constants.java)

### Important constants

- `MIN_REGISTRATION_HOURS_AHEAD = 48`
- `REGISTRATION_POINT_PENALTY = 50`
- the training-log window is 30 days, enforced directly in the validator and in `RegistrationService.countTrainingLogsInLast30Days(...)`

### What happens after a successful registration

When registration succeeds, the service:

- creates a new `Registration`
- marks it as `CONFIRMED`
- saves it in the registration repository
- increments the race's registered count
- persists the race update
- syncs the user's marathon points back through `UserService`
- writes an audit entry to `data/auditlogs.txt`

## US14 - Training Log Validation

### What the user story asks for

Training logs must be validated before saving so that unrealistic or invalid data is rejected. The requested checks are:

- distance must be between 1 km and 100 km
- pace must be between 3 and 10 min/km
- unusually high-distance logs should be flagged

### Where the code enforces it

- `TrainingLogValidator.validateNewLog(...)` checks the new-log rules before a log is saved
- `TrainingLogService.createLog(...)` creates the log, applies the high-distance flag if needed, and stores the entry
- `TrainingLogService.editLog(...)` enforces the edit window for existing logs

### Exact rule checks in code

The validator blocks new logs when:

- the date is in the future
- the distance is less than 1 km or greater than 100 km
- the duration is zero or negative
- the calculated pace is outside 3 to 10 min/km
- another log already exists for the same user with the same date and distance

### Flagging unusually high-distance logs

After validation passes, `TrainingLogService.createLog(...)` calculates the user’s average distance. If the new distance is at least 10 times the user’s average, the log is marked as flagged and gets the reason:

- `Distance is 10x higher than the user's average`

This means the log is still saved, but it is highlighted for review.

### Edit-window behavior

The current code also prevents editing a log after a long time has passed:

- `TrainingLogValidator.validateEditWindow(...)` blocks edits when the log is older than 6 months

That edit-window rule is not part of the short user story summary, but it is part of the implementation.

### Key implementation files

- [src/service/TrainingLogService.java](../src/service/TrainingLogService.java)
- [src/validation/TrainingLogValidator.java](../src/validation/TrainingLogValidator.java)
- [src/util/Constants.java](../src/util/Constants.java)

### Important constants

- `MIN_TRAINING_DISTANCE_KM = 1`
- `MAX_TRAINING_DISTANCE_KM = 100`
- `MAX_DAYS_TO_EDIT_LOG = 183`

### What happens after a successful log save

When a training log is created, the service:

- generates a new log id
- validates the log data
- optionally flags high-distance entries
- saves the log to the repository
- writes an audit entry to `data/auditlogs.txt`

## US15 - Forum Moderation Workflow

### What the user story asks for

Forum content must stay safe and relevant. The requested behavior is:

- posts containing links should go to manual approval
- posts older than one year should be removed automatically

### Where the code enforces it

- `ForumValidator.validateContent(...)` checks that content is present
- `ForumValidator.containsBannedWord(...)` and `ForumValidator.containsLink(...)` classify risky content
- `ForumService.submitPost(...)` creates the post and applies moderation flags
- `ForumService.approvePost(...)` approves posts that need manual review
- `ForumService.autoDeleteOldPosts(...)` marks old posts as deleted
- `RunnerMenu` submits posts and `AdminMenu` exposes approval actions

### Exact moderation behavior in code

When a runner submits a post:

- blank content is rejected
- posts containing banned words are flagged
- posts containing links are marked as requiring manual approval
- if a post is risky, the user is marked as risk-flagged
- if the user has 3 or more flagged posts, the code sets a temporary ban window

### Link detection rules

The current link detection is simple string matching. A post is treated as containing a link if it includes any of these patterns:

- `http://`
- `https://`
- `www.`

### Auto-deletion of old posts

`ForumService.autoDeleteOldPosts()` marks posts as deleted when their `createdAt` timestamp is more than one year old. It does not physically remove them from storage; it sets the deleted flag.

### Key implementation files

- [src/service/ForumService.java](../src/service/ForumService.java)
- [src/validation/ForumValidator.java](../src/validation/ForumValidator.java)
- [src/menu/RunnerMenu.java](../src/menu/RunnerMenu.java)
- [src/menu/AdminMenu.java](../src/menu/AdminMenu.java)

### Important notes

- posts with links are not automatically approved; they wait for admin review
- the moderation workflow combines post flags, user risk flags, approval state, and audit logging
- deleted posts stay in the repository but are marked as deleted so the app can hide them in views

## US16 - Email Service for Verification

### What the user story asks for

A new user should receive a verification email after registration. If the first send fails, the system should retry up to 3 times and mark the email as failed if all attempts fail.

### Where the code enforces it

- `UserService.registerUser(...)` creates the user and stores the account in pending state
- `EmailService.sendVerificationEmail(...)` simulates the email delivery attempts
- `MainMenu` calls the email service after registration

### Registration and verification flow

When a user registers:

- the account is created with status `Pending`
- the password is hashed before storage
- runners receive an initial marathon-point credit
- the email address is marked as not verified
- the user is saved to the repository
- the verification email routine is triggered afterward

When the email is verified later:

- `UserService.verifyEmail(...)` marks the email as verified
- the account status becomes `Verified`

### Retry behavior in the current code

`EmailService.sendVerificationEmail(...)` loops through 3 attempts and writes an audit log for each attempt. In the current implementation, the method always marks the email as delivered on the third attempt.

That means the code simulates retries, but it does not currently model a persistent final failure state.

### Key implementation files

- [src/service/EmailService.java](../src/service/EmailService.java)
- [src/service/UserService.java](../src/service/UserService.java)
- [src/menu/MainMenu.java](../src/menu/MainMenu.java)

## Shared rules and supporting files

### Constants that affect these user stories

- `MIN_REGISTRATION_HOURS_AHEAD = 48`
- `REGISTRATION_POINT_PENALTY = 50`
- `MIN_TRAINING_DISTANCE_KM = 1`
- `MAX_TRAINING_DISTANCE_KM = 100`
- `MAX_DAYS_TO_EDIT_LOG = 183`
- `TEMP_BAN_DAYS = 7`

### Repositories involved

- `RegistrationRepository` stores race registrations
- `TrainingLogRepository` stores training logs
- `ForumRepository` stores forum posts
- `UserRepository` stores user accounts
- `RaceRepository` stores race records

### Audit logging

These user-story flows write audit entries to:

- `data/auditlogs.txt`

The audit log is used for tracing registration, training, forum, verification, and moderation actions.

## Summary of the actual behavior

If you read the source together with this document, the high-level behavior is:

- US13 blocks invalid race registrations, requires recent training history, prevents duplicates and same-day conflicts, and charges 50 points for late registration within 7 days
- US14 validates new training logs for realistic distance and pace, rejects duplicates, and flags extreme distance logs for review
- US15 routes link-containing posts into manual moderation and auto-marks posts older than one year as deleted
- US16 creates new users in pending state, sends verification emails with a 3-attempt loop, and verifies accounts when the email is confirmed

If you want, I can also turn this into a shorter report-style document or add a diagram/flowchart version next.
