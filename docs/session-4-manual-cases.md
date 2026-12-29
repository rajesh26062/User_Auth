# Session 4 manual test cases

These cases are prepared for a human tester. No human execution was performed in Session 4, so every status is `Not executed`.

| ID | Preconditions | Steps | Expected result | Status |
|---|---|---|---|---|
| M01 | Registration page open | Submit blank form, then invalid email, then short password | Clear field-level validation and no account created | Not executed |
| M02 | Fresh synthetic email | Register valid account, repeat with email case changed | First succeeds, second returns duplicate error | Not executed |
| M03 | Registered synthetic account | Login with correct credentials | Dashboard opens and shows that account's name and email | Not executed |
| M04 | Registered synthetic account | Try wrong password and unknown email | Same generic invalid-credentials message | Not executed |
| M05 | Logged in | Open profile API or dashboard with no bearer access token | Backend returns unauthorized and no profile data appears | Not executed |
| M06 | Two synthetic accounts | Log in as each and inspect dashboard | Each account sees only its own profile | Not executed |
| M07 | Logged in | Reload dashboard and use browser back/direct dashboard URL | Session restores through refresh, then redirects after logout | Not executed |
| M08 | Logged in | Log out, reuse old dashboard tab and refresh cookie | Session and profile access are rejected | Not executed |
| M09 | Registration/login pages | Remove CSRF header with an API client | State-changing request returns 403 | Not executed |
| M10 | Logged in | Let access token expire or use a controlled expired-token fixture | Refresh creates a new access token; expired refresh requires login | Not executed |
| M11 | Two tabs | Trigger refresh simultaneously | Record both responses and whether the session is revoked | Not executed |
| M12 | Keyboard only | Tab through registration, login and logout controls, submit with Enter | Focus order is logical and all controls are operable | Not executed |
| M13 | Mobile viewport | Check 390px and 768px widths, rotate if practical | No horizontal overflow and controls remain usable | Not executed |
| M14 | Browser privacy tools | Inspect cookies and browser storage after login | Refresh is HttpOnly, no auth token is in localStorage or sessionStorage | Not executed |
