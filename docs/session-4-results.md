# Session 4 execution results

All data used in this session was synthetic. Services and browser binaries were confined to the User Auth workspace.

## Test matrix

| Layer | Command or method | Result |
|---|---|---|
| Backend regression | `./mvnw test` | 17 passed, 0 failed, 0 errors, 0 skipped |
| Playwright Java Chromium | `./mvnw -Pe2e -Duser.auth.browser=chromium test` | 4 passed, 0 failed, 0 errors, 0 skipped |
| Playwright Java WebKit | `./mvnw -Pe2e -Duser.auth.browser=webkit test` | 4 passed, 0 failed, 0 errors, 0 skipped |
| Playwright Java Firefox | `./mvnw -Pe2e -Duser.auth.browser=firefox test` | Blocked. Browser did not complete within the test timeout and was stopped |
| Human manual testing | No human tester executed cases | 0 executed |
| AI-assisted GUI testing | Browser registration, login, reload, profile, logout and invalid login | Completed in Session 3, separate from this automated matrix |

The final backend suite was run after the Session 4 test changes. The final Chromium and WebKit runs each executed the same four scenarios.

## Playwright scenarios

- Registration with a synthetic account.
- Password-mismatch validation before successful registration.
- Generic invalid-login error.
- Login and own profile display.
- Dashboard reload and refresh-cookie session restoration.
- Logout followed by direct dashboard access.
- Responsive layout at 390px with no horizontal overflow.

Duplicate-account handling, CSRF, expiry, refresh reuse, logout invalidation and account isolation remain covered by the 17 backend/API/integration tests.

## Concurrent refresh diagnostic

Two simultaneous refresh requests using the same synthetic refresh cookie returned `[200, 401]`. The losing request caused the session to be revoked under the existing rotation policy. A subsequent access request for the winning response was rejected. This is the documented multi-tab limitation. No authentication redesign was made.

## Defects found and fixed

- The initial Playwright class used JavaScript-style `goto`, causing compilation failure. It now uses Playwright Java `navigate`.
- Password locators were ambiguous because `Password` also matched `Confirm password`. Exact label matching fixed the test.
- Async status assertions initially checked before the browser updated the page. Explicit Playwright waits fixed the test.
- The E2E Maven profile inherited the default E2E exclusion. The profile now overrides that exclusion and runs only when `-Pe2e` is selected.
- The CI environment was missing `DB_TEST_URL`. It now points to the isolated CI test database.

No product authentication defect was found in the Session 4 checks.

## CI validation

`.github/workflows/ci.yml` was added. It defines Java 21, a MySQL 8.4 service, backend tests, local Playwright Chromium installation, application startup, health polling and Chromium E2E execution. The workflow was validated locally by running the equivalent Maven backend and Chromium commands. Hosted GitHub Actions execution was not performed.

## Containment

- Java, Maven cache, MySQL data, database temporary directory, Playwright binaries, Maven logs and reports are under `.local-tools` or `target` inside User Auth.
- MySQL remained on `127.0.0.1:33077` and used only the synthetic User Auth databases.
- No global browser, package, Homebrew or system library changes were made.
- The JAR, MySQL process and Playwright test process were stopped after verification.
- No commit, push, PR, deployment or hosted CI write occurred.

## Limitations

- Human manual execution remains outstanding.
- Firefox is blocked in this environment. Chromium and WebKit passed.
- CI workflow was not submitted to GitHub, so hosted runner behavior remains unverified.
- Accessibility keyboard traversal was documented as a manual case but not human-executed.

## Focused final QA round

- Added a targeted assertion that an unknown email and an incorrect password return the identical public response (`401` with the generic invalid-credentials error). A malformed login payload is asserted separately as `400` validation failure.
- Targeted authentication regression: **10 tests passed, 0 failed, 0 errors, 0 skipped**.
- Firefox was retried once with the existing workspace browser and a 180-second bound. The application started, but the Firefox Playwright suite did not complete and was stopped: **BLOCKED**, not counted as a pass.
- The concurrent refresh result remains `[200, 401]`; the losing reuse request revokes the session and the winning access token is then rejected. This remains a documented single-use rotation/multi-tab limitation. No redesign was made.
- The focused retry added no new Playwright methods. There remain **4 distinct Playwright methods**, executed previously in Chromium and WebKit (8 browser executions total); the Firefox retry is a blocked execution of those same four methods.

## Final QA execution matrix

The first two entries below are human results reported by the project owner. No additional human observations are inferred.

| Scenario | Execution type | Result | Evidence |
|---|---|---|---|
| 1. Registration success | Human-reported | PASS | Owner response: `Pass` |
| 2. Registration validation | Human-reported | PASS | Owner response: `pass` |
| 3. Invalid and valid login | AI-assisted GUI | PASS | Live UI showed generic invalid-login message, then dashboard navigation |
| 4. Dashboard own profile and reload | AI-assisted GUI | PASS | Live UI showed only the synthetic AI account profile after reload; no password hash in rendered page |
| 5. Logout and protected route | AI-assisted GUI | PASS | Logout returned to login; direct dashboard navigation after logout returned to login |
| 6. Keyboard login flow | AI-assisted GUI | PASS | Tab moved email → password → sign-in button; Enter submitted successfully |
| 7. Responsive layout | AI-assisted GUI | PASS | At 390×844, document scroll width equaled viewport width; no horizontal overflow |

The AI-assisted run used one newly created synthetic account and captured one sanitized dashboard screenshot in the browser session transcript. No human result was assigned to Scenarios 3–7.

## Final regression counts

- Distinct backend test methods in the final suite: **18**; final execution: **18 passed, 0 failed, 0 errors, 0 skipped**.
- Targeted `AuthenticationFlowTest`: **10 passed, 0 failed, 0 errors, 0 skipped**. The generic-response check is an assertion within the existing invalid-login method; the separate new method covers malformed payload status.
- Distinct Playwright methods: **4**.
- Browser executions: Chromium **4/4 passed** and WebKit **4/4 passed** (8 passed method executions); one Firefox suite retry was attempted and **BLOCKED** by timeout before completion.
