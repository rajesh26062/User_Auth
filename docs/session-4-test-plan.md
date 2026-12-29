# Session 4 risk-based QA plan

All test data is synthetic. A test is marked automated only when its command executed successfully. Human manual cases remain unexecuted unless a human performs them.

| ID | Risk area | Scenario | Expected result | Automation |
|---|---|---|---|---|
| REG-01 | Registration | Valid unique account | 201 and account persisted | Backend + E2E |
| REG-02 | Registration | Duplicate normalized email | 409 and one account | Backend + E2E |
| REG-03 | Validation | Empty, malformed and short fields | 400 with useful message | Backend |
| REG-04 | Password | Password over BCrypt byte limit | 400 and no hash created | Backend |
| AUTH-01 | Login | Correct credentials | Access JWT and refresh cookie | Backend + E2E |
| AUTH-02 | Login | Wrong or unknown credentials | Same generic 401 response | Backend + E2E |
| AUTH-03 | Authorization | No, malformed or swapped token | 401 | Backend |
| AUTH-04 | Authorization | Own profile | Only current user's profile | Backend + E2E |
| AUTH-05 | Isolation | Two accounts | Each sees its own profile | Backend |
| TOK-01 | Refresh | Valid refresh | New access and rotated cookie | Backend + E2E |
| TOK-02 | Refresh | Reuse old refresh | 401 and session revoked | Backend |
| TOK-03 | Expiry | Expired access and refresh | 401 | Backend |
| TOK-04 | Concurrency | Two refresh requests with same cookie | Observe actual behavior and document it | Live diagnostic |
| OUT-01 | Logout | Logout then use old access and refresh | Both rejected | Backend + E2E |
| SEC-01 | CSRF | State-changing request without token | 403 | Backend |
| UI-01 | Navigation | Reload dashboard | Session restores through refresh | E2E |
| UI-02 | Navigation | Back/direct dashboard after logout | Login page | E2E |
| UI-03 | Accessibility | Keyboard tab order and labels | Form controls reachable and labelled | Human pending |
| UI-04 | Responsive | 390 px viewport | No horizontal overflow | E2E |
| UI-05 | Browser matrix | Chromium, Firefox and WebKit | Core flow result recorded | Chromium planned, others conditional |
