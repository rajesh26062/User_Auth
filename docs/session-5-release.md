# Session 5 release preparation record

## Completed

- Expanded the README with implemented scope, exact stack, architecture diagram, lifecycle, structure, setup, tests, screenshots, results, limitations and author link.
- Added `docs/architecture.md`, `docs/license-review.md` and `docs/release-readiness.md`.
- Added MIT LICENSE for Rajesh Kishor Chaudhary (2026).
- Added four opt-in Playwright screenshot captures under `docs/screenshots/`; all use synthetic data and masked passwords.
- Resolved 111 unique test-scope Maven coordinates and added `docs/dependency-tree.txt`, `docs/dependency-sbom.tsv` and `docs/dependency-audit.md`.
- Separately inspected reachable Git author/committer metadata: four email fields across two commits, two GitHub/no-reply-style and two other-domain fields. Values are intentionally not reproduced; history was not rewritten.
- Updated `.env.example` to the approved isolated local MySQL port `33077`.
- Parsed `.github/workflows/ci.yml` locally and ran its equivalent backend/Chromium commands with the project-local toolchain.
- Reproducibility smoke check: `./mvnw -B -DskipTests package` completed successfully using the existing project-local Java/Maven cache. A literal fresh checkout was not created because the approved feature work is uncommitted and the remote still points to the pre-replacement CRA history.

## Final evidence

| Check | Result |
|---|---|
| Backend/API baseline | 18/18 passed |
| Chromium after screenshot change | 4/4 passed |
| WebKit after screenshot change | 4/4 passed |
| Firefox | Previously bounded retry BLOCKED; no new retry performed |
| Screenshot artifacts | 4 PNG files, synthetic data only |
| YAML and whitespace validation | Passed |
| Maven package smoke check | Passed |

## Privacy and history review

- `.local-tools/`, `target/`, `.env` and runtime credentials are ignored and no such paths are tracked.
- Current tracked-file and reachable-history scans found no private-key markers, JWT-shaped values, credential assignments or personal email-domain records. Expected source terms such as password validation are not credentials.
- Git metadata is a separate publication consideration: the two other-domain fields may be personal contact metadata and require owner review before publishing.
- Git history contains two reachable commits: the original CRA starter and the README update. No secret category was found in either commit.

## Release inventory

Intended release additions/changes are the Spring Boot/Maven source and tests already prepared in Sessions 2–4, the expanded `README.md`, `.env.example`, `LICENSE`, `docs/` documentation, `.github/workflows/ci.yml` and four files under `docs/screenshots/`. The obsolete CRA starter files remain deletions from the approved replacement scope. `.local-tools/`, `target/`, generated reports, runtime databases, logs and actual environment files are excluded.

The deletion count is exactly **16**, reconciled as:

1. `package-lock.json`
2. `package.json`
3. `public/favicon.ico`
4. `public/index.html`
5. `public/logo192.png`
6. `public/logo512.png`
7. `public/manifest.json`
8. `public/robots.txt`
9. `src/App.css`
10. `src/App.js`
11. `src/App.test.js`
12. `src/index.css`
13. `src/index.js`
14. `src/logo.svg`
15. `src/reportWebVitals.js`
16. `src/setupTests.js`

## Publication gate

Local release preparation is **GO**. Publication is **NO-GO until explicit approval** for commit/push, owner review of non-GitHub Git email metadata, packaged-distribution notices and hosted GitHub Actions verification.
