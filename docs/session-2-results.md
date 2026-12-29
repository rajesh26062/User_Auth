# Session 2 execution results

The application was tested against isolated synthetic `user_auth_dev` and `user_auth_test` MySQL 8.4.13 databases. No other database was accessed. This document records completed checks only.

## Environment

- Portable Eclipse Temurin Java 21.0.13.1 under `.local-tools/jdk`. The downloaded archive matched the checksum published in Adoptium release metadata.
- Maven 3.9.9 under `.local-tools/.m2/wrapper/dists`. Its ZIP matched Maven Central's SHA-512 checksum.
- Existing MySQL server binary was used read-only with two libraries copied into `.local-tools/mysql` for process-local loading. Database files, socket, PID, temporary files and logs were kept in `.local-tools` for the final run.
- MySQL bound only to `127.0.0.1:33077`. Spring Boot bound only to `127.0.0.1:8080`.
- Generated database credentials were stored in `.local-tools/mysql/runtime.env`, an ignored file with mode 0600. Their values are not included here.

## Automated tests

The final `./mvnw package` invocation exited successfully and produced `target/user-auth-0.1.0-SNAPSHOT.jar`. Surefire XML reports show 7 tests run, 7 passed, 0 failed, 0 errors and 0 skipped.

| Suite | Tests | Failed | Errors | Skipped |
|---|---:|---:|---:|---:|
| RegistrationApiTest | 3 | 0 | 0 | 0 |
| RegistrationPersistenceTest | 1 | 0 | 0 | 0 |
| RegistrationServiceTest | 3 | 0 | 0 | 0 |

## Live checks

- Flyway migration version 1 applied to both isolated databases.
- Registration returned 201 and public profile fields only.
- Duplicate registration returned 409.
- Invalid email returned 400.
- A five-character password returned 400. Persistence was not queried for that specific request.
- Missing CSRF token returned 403.
- Direct dashboard access returned 403.
- Development database held two synthetic users after API and browser checks. The test database held zero users after the transactional test.
- The saved password had BCrypt format and 60-character length. The persistence test also verified BCrypt matches the synthetic input and the stored value differs from plaintext.
- The registration page served successfully from the packaged JAR after a restart.
- AI-assisted browser checks observed a password mismatch message and successful registration. At a 390 px viewport, document scroll width equaled 390 px.

## Limitations

- Human manual testing: 0 cases.
- Playwright Java browser automation: not implemented or executed in Session 2.
- Cross-browser coverage: not executed.
- Login, logout, JWT and protected profile behavior belong to Session 3.
- The first isolated MySQL start inherited a system temporary directory. It was stopped and restarted with `--tmpdir` inside `.local-tools/mysql/tmp`. The final setting was verified. No temporary files from the first start were identified, though absence cannot be guaranteed.
- The copied MySQL library uses a newer patch version than the installed server's requested library name. The isolated server initialized, migrated, served requests and persisted data successfully. This workaround should not be treated as a production installation.
