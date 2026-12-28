# Release-readiness checklist

## Verified

- [x] Backend/API final gate: 18/18 passed.
- [x] Four distinct Playwright methods: Chromium 4/4 and WebKit 4/4.
- [x] Firefox retry bounded once and documented BLOCKED.
- [x] Human and AI-assisted results kept separate.
- [x] Registration, login, protected profile, reload, logout, CSRF, expiry, rotation, reuse, isolation and validation evidence documented.
- [x] Synthetic screenshots captured and linked from the README.
- [x] `.env`, `.local-tools`, `target`, databases, logs and browser caches ignored.
- [x] No credentials, tokens or personal records added to source or documentation.
- [x] MIT License prepared for Rajesh Kishor Chaudhary (2026).
- [x] CI workflow parsed and its equivalent local commands validated.

## Pending before publication

- [x] Review the final diff and intended release inventory with the owner.
- [x] Complete a resolved-dependency license/SBOM and notices review; packaged-binary notices remain a future distribution gate.
- [ ] Owner review of two non-GitHub Git author/committer email metadata fields; no history rewrite performed.
- [ ] Obtain explicit approval to commit and push.
- [ ] After publishing approval, verify hosted GitHub Actions and record the run URL/result.

## GO / NO-GO

**GO for release preparation; NO-GO for publication today.** The source package is portfolio-ready locally, but no commit, push, hosted CI run or deployment is authorized yet.
