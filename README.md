# User Auth

User Auth is a focused authentication portfolio project. It demonstrates registration, secure password handling, JWT access/refresh sessions, CSRF protection, a protected profile dashboard and risk-based QA without adding unrelated product features.

## Implemented scope

- Registration with field validation, password confirmation and duplicate-email handling.
- Login with BCrypt password verification and generic invalid-credential errors.
- Short-lived access JWT held in JavaScript memory.
- HttpOnly, SameSite=Strict refresh cookie with refresh-token hashing, rotation and server-side revocation.
- Logout that revokes the session and clears the refresh cookie.
- Protected `GET /api/users/me` returning only the authenticated user’s synthetic name, email and ID.
- Plain responsive HTML/CSS/JavaScript UI served by Spring Boot.
- Flyway-managed MySQL schema and focused automated/API/browser tests.

This project intentionally does not include roles, social login, OTP, email verification, payments or e-commerce functionality.

## Verified stack

| Component | Version / choice |
|---|---|
| Java | 21 |
| Spring Boot | 3.5.9 |
| Spring Security | Managed by Spring Boot 3.5.9 |
| Build | Maven Wrapper; Maven 3.9-compatible |
| Database | MySQL 8.4, isolated synthetic databases |
| Migrations | Flyway 11.7.2 (managed dependency) |
| JDBC driver | MySQL Connector/J 9.5.0 |
| Browser automation | Playwright Java 1.52.0 + JUnit 5 |
| Frontend | Plain HTML, CSS and JavaScript |

## Architecture

```mermaid
flowchart LR
  UI[Plain browser UI] -->|CSRF + JSON| API[Spring Boot REST API]
  API --> SEC[Spring Security filters]
  SEC --> AUTH[AuthService / JwtService]
  AUTH --> DB[(MySQL: users + auth_sessions)]
  API --> PROFILE[/Protected profile API/]
  UI -->|access JWT in memory| PROFILE
  UI -->|HttpOnly refresh cookie| REFRESH[/Refresh + rotation/]
```

### Authentication lifecycle

1. The browser obtains a CSRF token from `GET /api/csrf`.
2. Registration stores a BCrypt password hash; the database enforces a unique email.
3. Login returns a short-lived access JWT and sets a refresh JWT in an HttpOnly, SameSite=Strict cookie.
4. The access token stays in JavaScript memory and is sent as a bearer token to the protected profile API.
5. Refresh validates the JWT and server-side session, compares the stored refresh-token hash, rotates the token and updates the hash.
6. Reuse of an older refresh token revokes the session. Logout revokes the session and expires the cookie.
7. A dashboard reload restores the access token through refresh; it never displays a profile before the protected API succeeds.

The refresh cookie uses `Secure` when the request is HTTPS. Local development uses HTTP on loopback only; production hosting requires HTTPS.

## Project structure

```text
src/main/java/com/rajesh/userauth/
  config/       Security and application configuration
  controller/   REST endpoints
  dto/          Validated request/response records
  entity/       User and refresh-session entities
  exception/    Safe public API error mapping
  repository/  Spring Data repositories
  service/     Registration, authentication and JWT lifecycle
src/main/resources/
  static/       Plain HTML, CSS and JavaScript UI
  db/migration/ Flyway SQL migrations
src/test/java/
  controller/   API and authentication integration tests
  service/      Registration persistence/service tests
  e2e/          Playwright Java browser tests
docs/            Test plan, cases, results and release evidence
.github/workflows/ci.yml
```

## Local setup and run

Use a dedicated synthetic MySQL instance. Do not reuse another project’s database or credentials.

1. Create `user_auth_dev` and `user_auth_test`, and a restricted local user with access only to those databases.
2. Copy `.env.example` to `.env`, set local values, and keep `.env` untracked:

   ```bash
   cp .env.example .env
   set -a; source .env; set +a
   ```

3. Set `JWT_SECRET` to a Base64 value containing at least 32 random bytes.
4. Start the application:

   ```bash
   ./mvnw spring-boot:run
   ```

5. Open [http://127.0.0.1:8080/register.html](http://127.0.0.1:8080/register.html).

The approved local verification used Java 21, Maven Wrapper and an isolated MySQL listener on `127.0.0.1:33077`; those portable tools and runtime credentials are intentionally ignored and are not part of the release inventory.

## Test commands

Backend/API and persistence tests:

```bash
./mvnw -B test
```

Install Playwright browsers only into a project-local directory, then run the browser suite against a running local application:

```bash
export PLAYWRIGHT_BROWSERS_PATH="$PWD/.local-tools/playwright-browsers"
./mvnw -B -Dexec.mainClass=com.microsoft.playwright.CLI \
  -Dexec.args="install chromium" exec:java
./mvnw -B -Pe2e -Duser.auth.browser=chromium test
```

To regenerate the checked-in synthetic screenshots, add `-Duser.auth.captureScreenshots=true` to the E2E command.

Use `-Duser.auth.browser=webkit` or `firefox` only when those project-local browser binaries are available. Firefox is currently documented as blocked by a timeout in this environment.

## Verified results

| Area | Result |
|---|---|
| Backend/API final gate | 18 passed, 0 failed, 0 errors, 0 skipped |
| Targeted authentication regression | 10 passed, 0 failed, 0 errors, 0 skipped |
| Playwright Chromium | 4/4 methods passed |
| Playwright WebKit | 4/4 methods passed |
| Playwright Firefox | Blocked after one bounded retry |
| Human QA | 2 owner-reported PASS scenarios; details intentionally not inferred |
| AI-assisted GUI QA | 5 PASS scenarios |

The four Playwright methods cover registration/validation, invalid login, login/profile/reload/logout and responsive layout. Browser executions are reported separately from unique methods. See the complete [Session 4 results](docs/session-4-results.md) and [manual case matrix](docs/session-4-manual-cases.md).

## Screenshots

These screenshots use synthetic data and were generated by the opt-in Playwright capture flag:

![Registration validation](docs/screenshots/registration-validation.png)

![Registration success](docs/screenshots/registration-success.png)

![Generic invalid login](docs/screenshots/login-invalid.png)

![Protected dashboard](docs/screenshots/dashboard-profile.png)

## API endpoints

| Method | Path | Auth required | Description |
|---|---|---|---|
| GET | `/api/csrf` | No | Returns the CSRF token used for state-changing requests. |
| POST | `/api/auth/register` | No | Validates and creates a user account. |
| POST | `/api/auth/login` | No | Verifies credentials and issues an access token plus refresh cookie. |
| POST | `/api/auth/refresh` | Refresh cookie + CSRF | Rotates the refresh session and returns a new access token. |
| POST | `/api/auth/logout` | Refresh cookie + CSRF | Revokes the refresh session and clears the cookie. |
| GET | `/api/users/me` | Bearer access JWT | Returns only the authenticated user’s profile. |

## Interview explanation

This project uses Spring Boot with plain HTML/CSS/JavaScript instead of Django + React because the approved scope focused on demonstrating Java/Spring Security authentication and QA fundamentals with the smallest maintainable frontend, while React is reserved for the later e-commerce project.

## QA documentation

- [Session 2 test plan and results](docs/session-2-test-plan.md) · [results](docs/session-2-results.md)
- [Session 3 authentication results](docs/session-3-results.md)
- [Session 4 risk-based test plan](docs/session-4-test-plan.md)
- [Session 4 manual cases](docs/session-4-manual-cases.md)
- [Session 4 execution results and final QA matrix](docs/session-4-results.md)
- [Architecture notes](docs/architecture.md)
- [Release-readiness checklist](docs/release-readiness.md)
- [License and author review](docs/license-review.md)
- [Dependency SBOM/license review](docs/dependency-audit.md)
- [Session 5 release preparation record](docs/session-5-release.md)
- [GitHub Actions workflow](.github/workflows/ci.yml)

## Known limitations and release status

- Firefox browser automation is blocked by a timeout in this local environment; Chromium and WebKit pass.
- Two simultaneous refresh requests can produce `[200, 401]`; the losing reuse request revokes the session. This is documented single-use rotation behavior and was not redesigned.
- Hosted GitHub Actions is passing on `master` (run [52488412852](https://github.com/rajesh26062/User_Auth/actions/runs/52488412852)).
- Reachable Git metadata contains two non-GitHub author/committer email fields; their values were not reproduced and require owner review before publication.
- The application is a local portfolio project and has not been deployed or penetration-tested.

## Author

Rajesh Kishor Chaudhary · [github.com/rajesh26062](https://github.com/rajesh26062)
