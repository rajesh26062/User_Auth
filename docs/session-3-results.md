# Session 3 execution results

## Design

Access JWTs expire after 15 minutes by default and remain in JavaScript memory. Refresh JWTs expire after seven days by default and are held in an HttpOnly, SameSite=Strict cookie. The cookie has `Secure` on HTTPS. Refresh-token hashes, expiry and revocation state are stored in MySQL. A refresh rotates the token. Reusing an old token revokes its session. The protected profile API checks the JWT and live server-side session on every request.

CSRF tokens are backed by a Spring Security HTTP session and required for registration, login, refresh and logout. This session exists for CSRF protection. Authentication remains based on JWTs and the `auth_sessions` table. No permissive CORS policy is configured.

## Final automated run

`./mvnw package` completed successfully and produced `target/user-auth-0.1.0-SNAPSHOT.jar`. Maven Surefire XML shows 17 tests run, 17 passed, 0 failures, 0 errors and 0 skipped.

| Suite | Tests | Failures | Errors | Skipped |
|---|---:|---:|---:|---:|
| RegistrationApiTest | 3 | 0 | 0 | 0 |
| RegistrationPersistenceTest | 1 | 0 | 0 | 0 |
| RegistrationServiceTest | 4 | 0 | 0 | 0 |
| AuthenticationFlowTest | 9 | 0 | 0 | 0 |

The authentication tests cover login success and failure, own profile, missing and invalid bearer tokens, refresh rotation and reuse, logout invalidation, CSRF, expired access and refresh JWTs, token-type separation, and account isolation. Expiry was tested using signed tokens with past expiry claims. No wall-clock wait was used.

## Live verification

- Synthetic HTTP requests returned 201 for registration, 200 for login and profile, 401 for invalid login and missing bearer access, 200 for refresh, 401 for old refresh-token reuse, 401 for access after reuse, 204 for logout, and 401 for access and refresh after logout.
- An initial diagnostic script sent the wrong cookie context and produced an inconsistent result. A corrected request sent the old refresh cookie and matching CSRF session explicitly. It returned 401, followed by 401 for the newer access token. The automated integration test confirmed the same result.
- MySQL `user_auth_dev` contained only synthetic user records. `auth_sessions` contained 64-character hashes and revoked records. `user_auth_test` contained zero user and session rows after transactional tests. Flyway reached version 4 in both databases.
- A request bearing an untrusted Origin received no `Access-Control-Allow-Origin` header.
- The rebuilt app returned 400 for a multibyte password above the BCrypt limit, 201 for valid registration, 200 for valid login and 401 for an overlimit login attempt.
- AI-assisted browser testing completed registration, login, own-profile display, page reload session restoration, logout, rejection of direct dashboard return, and generic invalid-login feedback.
- The ignored local credential file remained mode 0600. A code search found no `localStorage` or `sessionStorage` use.

## Confirmed fixes

- New MySQL `CHAR` columns failed Hibernate validation. V3 and V4 migrations aligned the session ID and refresh-hash columns with the entity mapping. Tests passed after both migrations.
- On a failed logout request, the browser previously redirected even though the refresh cookie could remain valid. The UI now stays on the dashboard with a retry message unless the server confirms logout.
- Registration and login now reject passwords over BCrypt's 72-byte UTF-8 input limit. A multibyte regression test verifies the boundary. [OWASP password storage guidance](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html).

## Limitations and risks

- Human manual tests: 0. Browser checks were AI-assisted.
- Playwright Java and cross-browser checks were not executed in Session 3. They remain Session 4 work.
- Refresh-token reuse revokes the whole session. Two tabs refreshing at nearly the same time could therefore invalidate each other. This is a security/usability tradeoff to revisit if multi-tab behavior becomes a requirement.
- The dashboard HTML is served publicly. It contains no user profile until the protected API authorizes the request.
- Local HTTP uses a refresh cookie without `Secure`; HTTPS enables `Secure`. No hosted HTTPS environment was tested.
- Full threat modeling, dependency review and hosted CI remain outside this session.
