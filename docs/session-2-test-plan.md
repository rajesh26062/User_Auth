# Session 2 test plan

Only synthetic local identities may be used. No existing user database is in scope.

| ID | Type | Scenario | Expected result | Execution |
|---|---|---|---|---|
| R01 | Positive | Register a valid synthetic user | 201, profile fields returned, BCrypt hash stored | Passed through API and database check |
| R02 | Negative | Submit invalid email | 400, no user saved | 400 verified; absence of save verified by API test |
| R03 | Boundary | Password shorter than 12 characters | 400, no user saved | 400 verified; absence of save not checked for this request |
| R04 | Negative | Repeat normalized email | 409, one account stored | Passed through API |
| R05 | Security | Submit without CSRF token | 403 | Passed through API |
| R06 | Security | Access dashboard directly | Denied | Passed, HTTP 403 |
| R07 | UI | Submit mismatched passwords | Inline error, no request sent | Inline error observed; request count not measured |
| R08 | UI | View registration at mobile width | No horizontal overflow | Passed at 390 px in AI-assisted browser |

Automated results and local environment details are recorded in `session-2-results.md`.
