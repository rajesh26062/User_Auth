# Dependency SBOM, license and notice review

## Resolution evidence

The Maven Wrapper resolved the complete test-scope dependency tree without changing `pom.xml` or adding a reporting dependency:

- Direct dependencies declared in `pom.xml`: **11**.
- Unique resolved Maven coordinates in the test-scope tree: **111**.
- Full tree: [`dependency-tree.txt`](dependency-tree.txt).
- Coordinate/license metadata inventory: [`dependency-sbom.tsv`](dependency-sbom.tsv).
- Resolution log: `.local-tools/logs/session5-dependency-tree-run.log` (local, ignored).

The inventory records POM license metadata where present. A `NO_LICENSE_TAG` entry does not mean “unlicensed”; it means the artifact POM did not repeat an inherited or embedded license declaration. Those entries require upstream notice verification before redistributing a packaged binary.

## License categories and obligations

| Category observed | Examples in resolved graph | Release obligation |
|---|---|---|
| Apache-2.0 | Spring Boot/Spring Security, Spring Framework, Jackson, Flyway OSS parent, Playwright parent | Preserve license text and any applicable NOTICE when redistributing binaries or bundled copies. |
| EPL-2.0 / EDL-1.0 | JUnit, AspectJ, selected Jakarta APIs | Preserve the relevant license/notice terms; do not remove upstream notices. These are compatible with an MIT-licensed project source. |
| LGPL-2.1-or-later | Hibernate ORM | Preserve the library license and notices. No Hibernate source was modified or copied into this repository. |
| GPLv2 with Universal FOSS Exception | MySQL Connector/J 9.5.0 | Preserve the connector license and exception. Review the exact binary-distribution terms before shipping a packaged application. |
| BSD-3-Clause / MIT | Hamcrest, ASM, Mockito and other test dependencies | Preserve copyright/license notices where redistributed. |

## Compatibility conclusion

No genuine incompatibility with the project’s MIT source license was found. MIT can license this repository’s original source while third-party dependencies retain their own licenses. The important distinction is that MIT does not relicense dependencies. The MySQL Connector/J GPL/FOSS-exception terms and LGPL/EPL/EDL notice obligations remain applicable to any distributed binary or dependency bundle.

The Playwright driver and browser binaries are test-only, downloaded under ignored `.local-tools/` paths and are not part of the intended source release. The CI workflow installs Chromium on the hosted runner; it does not commit browser binaries.

## Notice decision

No third-party source was copied into the repository, so no new bundled NOTICE file is required for the source-only release at this stage. Before publishing a packaged binary or container, generate a resolved-dependency SBOM in the chosen release format and include all required Apache, EPL/EDL, LGPL, GPL/FOSS-exception, BSD and MIT notices. This final packaged-distribution step remains a publication gate rather than a blocker for the source portfolio package.

## Limitations

The TSV is a review inventory, not a signed SPDX or CycloneDX document. POM metadata can be inherited or incomplete, and license compatibility is not a substitute for legal advice. No dependency was upgraded, removed or replaced merely to produce this report.
