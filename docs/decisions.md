# Engineering Decision Log

Date: 2026-08-16

## Purpose

This file records the decisions made during the repository review and implementation session.
The repository is a portfolio/reference project used to demonstrate senior SDET and test
architecture reasoning. It is not intended to be advertised as a universal or production-ready
automation framework.

Each decision below records what was chosen, why it was chosen, and what changed. The log also
identifies features that were deliberately not added so the portfolio remains credible and
focused.

## Session timeline

1. The existing Selenium Java repository was reviewed alongside the separate Playwright Python
   repository.
2. A companion-project link was added to the Selenium README in commit `7c6ca0d`.
3. The companion section was moved to the end in commit `9d3efad` so it would not overshadow the
   current Java project.
4. The Java repository was assessed for resume/showcase readiness. The audit found false-green
   Maven behavior, an unverified CI story, parallel WebDriver startup races, placeholder API
   behavior, shared cleanup state, outdated documentation, and no enforced quality gates.
5. An implementation plan was created and executed in this order: build correctness, session
   isolation, real API contracts, unit/quality gates, CI, documentation, license, and verification.
6. The final positioning was narrowed to a portfolio reference implementation so the feature set
   demonstrates engineering judgment without claiming production operations or universality.

## Decisions implemented

### D-001: Position the repository as a reference project

Decision: Describe it as a quality-engineering portfolio/reference implementation, not a
drop-in production framework.

Why: The repository runs against public practice applications and does not include the operating
model, support commitments, compatibility guarantees, infrastructure, or organizational adoption
evidence required for a real production framework.

Changes:

- Renamed the displayed project title to `Selenium Java Quality Engineering Reference Project`.
- Added explicit scope and non-goals to the README.
- Kept the package/repository structure stable to avoid an unrelated migration.

### D-002: Keep the Playwright project visible but secondary

Decision: Link the Playwright Python project only in a final companion section.

Why: The two repositories show comparable design thinking in different stacks, which is valuable
on a resume, but the Java README should explain the Java project first.

Changes:

- Added the Playwright repository link and a concise capability comparison.
- Kept that section last and explicitly stated that it does not take focus from this project.

### D-003: Use a supported Java and Maven baseline

Decision: Require Java 17 and Maven 3.9+, and pin stable dependency/plugin versions instead of
pre-release versions.

Why: Java 17 is a widely used LTS baseline and supports records for compact DTO contracts. Maven
Enforcer makes local and CI behavior consistent.

Changes:

- Upgraded the compiler release to Java 17.
- Added Maven Enforcer checks for Java, Maven, and duplicate dependency declarations.
- Upgraded Selenium, TestNG, REST Assured, Surefire, Allure, Jackson, Log4j2, and build plugins.

### D-004: Make failures impossible to ignore accidentally

Decision: Test failures and TestNG configuration failures must produce a non-zero Maven exit code.
Automatic retry was removed from every suite.

Why: The previous `testFailureIgnore=true` setting produced a successful Maven build despite a
TestNG configuration failure. Blanket retry could also conceal a first-attempt failure and make
the project appear more stable than it is.

Changes:

- Set Surefire `testFailureIgnore=false`.
- Upgraded Surefire to 3.5.6.
- Removed retry listeners/analyzers and their suite registrations.
- Allowed setup, teardown, and cleanup exceptions to propagate into TestNG/Maven.

### D-005: Keep the default build fast and deterministic

Decision: `mvn clean verify` runs unit tests and local quality gates. Live API and UI suites run as
separate commands and separate CI jobs.

Why: A default build should diagnose code-quality regressions without depending on two public
services or a browser. Separate integration jobs preserve clear failure ownership.

Changes:

- Added `unit.xml` as the default TestNG suite.
- Created independent CI jobs for quality gates, live API contracts, and UI sanity.

### D-006: Isolate UI state per test

Decision: Create and close a fresh Chrome/WebDriver session for every UI test method while
parallelizing the four test classes.

Why: Class-scoped sessions allowed tests to share cookies, local storage, cart state, and failure
side effects. Per-test sessions provide a stronger and easier-to-explain isolation boundary.

Changes:

- Moved driver creation from `@BeforeClass` to `@BeforeMethod`.
- Moved driver shutdown to `@AfterMethod(alwaysRun = true)`.
- Retained `ThreadLocal<WebDriver>` so each worker owns its session.
- Removed manual shared-state resets that became unnecessary with fresh sessions.
- Increased UI suite workers to four, matching the four UI classes.

### D-007: Serialize only the unsafe driver-startup section

Decision: Synchronize ChromeDriver construction, not the full browser test.

Why: The observed Windows failure was a Selenium Manager temporary-executable extraction race.
Serializing complete tests would eliminate useful parallelism; serializing only startup removes
the race while allowing all active sessions to execute concurrently.

Changes:

- Added a narrow startup lock around `new ChromeDriver(options)`.
- Kept all navigation and test execution outside the lock.
- Added defensive checks for missing or duplicate thread-bound sessions.

### D-008: Replace placeholder API examples with a real practice API

Decision: Use Restful Booker auth and booking CRUD endpoints instead of JSONPlaceholder examples
and fictional SauceDemo API paths.

Why: JSONPlaceholder simulates writes and cannot demonstrate real authentication, resource
ownership, update behavior, or cleanup. Restful Booker was designed for API testing practice and
supports those behaviors.

Changes:

- Added configurable Restful Booker base URL and credentials.
- Replaced placeholder endpoint mapping with `/auth`, `/booking`, and `/ping`.
- Replaced `SampleApiTest` with five real health/auth/create/read/update/delete contract tests.
- Changed the HTTP client to throw contextual exceptions rather than swallowing transport errors.

### D-009: Use DTOs and JSON Schemas together

Decision: Model requests/responses with Java records and validate live response shapes with JSON
Schema.

Why: DTOs provide compile-time intent and readable domain assertions. Schemas catch missing,
extra, or incorrectly typed fields before deserialization hides structural drift. The two checks
demonstrate complementary contract strategies.

Changes:

- Added auth, booking, booking-date, and booking-response records.
- Added auth-response, booking, and booking-response schemas.
- Added typed `ApiResponse.bodyAs(...)` deserialization with explicit contract errors.

### D-010: Give every API test ownership of its data and cleanup

Decision: Each parallel API method receives its own client, token, cleanup registry, and unique
booking payload.

Why: A static list and suite-level cleanup can mix resources between workers and leave data behind
when a suite aborts. Per-test ownership makes teardown deterministic and attributable.

Changes:

- Added UUID/thread-derived booking data.
- Added a thread-bound API test context created in `@BeforeMethod`.
- Registered only bookings created by the current test.
- Deleted registered resources in `@AfterMethod`; cleanup failure fails the build.
- Removed the old static cleanup class and empty cleanup suite.

### D-011: Enforce meaningful, bounded automated quality gates

Decision: Add unit tests, a 70% line-coverage gate for the newly designed API domain packages,
Checkstyle, SpotBugs, and Maven Enforcer.

Why: A resume project should show executable quality policy. Applying a high coverage percentage
to Selenium page objects would encourage artificial tests and misleading metrics, so coverage is
enforced only where isolated unit testing provides genuine value.

Changes:

- Added 19 unit-test invocations covering DTO mapping, request construction, data factories,
  domain client routing, cleanup success, and cleanup failure.
- Added JaCoCo reporting and a 70% API-domain line gate.
- Added repository-owned Checkstyle and SpotBugs configurations.
- Fixed all surfaced medium/high static-analysis findings; one documented dependency-injection
  false positive is narrowly excluded for `BookingCleanup`.

### D-012: Split CI by diagnostic responsibility

Decision: Use three GitHub Actions jobs: local quality gates, API contracts, and UI sanity.

Why: Separate jobs show whether a failure is deterministic code quality, external API behavior,
or browser/UI behavior. A single large job would be harder to diagnose and rerun selectively.

Changes:

- Added push, pull-request, and manual triggers.
- Added Java 17 setup and Maven dependency caching.
- Uploaded Surefire, JaCoCo, Checkstyle, SpotBugs, Allure, logs, and screenshots even on failure.
- Added concurrency cancellation for obsolete runs.
- Added a README status badge.
- Simplified the existing GitLab pipeline to equivalent strict quality/API/UI jobs so it cannot
  retain the old false-green behavior.

### D-013: Add dependency maintenance without adding infrastructure

Decision: Add weekly Dependabot checks for Maven and GitHub Actions.

Why: This demonstrates dependency lifecycle awareness with minimal repository complexity. A full
release/update platform would be outside the portfolio scope.

Changes:

- Added Maven and GitHub Actions entries in `.github/dependabot.yml`.

### D-014: Keep observability practical

Decision: Retain Allure, browser screenshots, console logs, request/response attachments, Log4j2,
and optional TestRail/Slack examples.

Why: Failure evidence and optional integration seams are relevant senior-SDET concerns. Building
full dashboards, alert routing, or organization-specific connectors would be out of scope.

Changes:

- Preserved Allure step annotations and failure screenshots.
- Added REST Assured request/response evidence through the Allure filter.
- Made missing-driver failure capture safe.
- Kept TestRail disabled unless explicitly configured.
- Did not expand Slack, email, or TestRail into production integration products.

### D-015: Make the project openly reusable as source

Decision: Use the MIT License.

Why: The user requested an open-source portfolio project. MIT is simple, permissive, and suitable
for learning/reference code.

Changes:

- Added `LICENSE` with a 2026 copyright notice.
- Added Maven license metadata and a README license badge.

### D-016: Keep documentation verifiable

Decision: Document only behavior supported by code and executed tests.

Why: The previous README had outdated versions, incorrect test counts, placeholder API claims,
and an inaccurate CI-stage count. Inflated documentation weakens a senior-level portfolio.

Changes:

- Rewrote architecture, configuration, commands, test inventory, CI evidence, and isolation
  guarantees.
- Recorded 19 unit invocations, 5 API tests, 14 sanity UI tests, and 29 full UI tests.
- Added this decision log and linked it from the README.

### D-017: Synchronize UI actions instead of retrying tests

Decision: Retry a browser interaction only while the element is temporarily non-interactable,
intercepted, or stale; do not retry the complete test.

Why: A Linux CI run on Chrome 151 exposed the SauceDemo side-menu animation: the logout element
was present but not yet interactable. The former helper returned a boolean that the caller ignored,
then clicked immediately. A bounded action-level wait models the UI transition while preserving
strict test-failure semantics and avoiding blanket test retries.

Changes:

- Added a bounded, polling `clickWhenInteractable` primitive to `UiBase`.
- Changed logout to use the synchronized click result instead of ignored precondition booleans.
- Kept automatic TestNG retries disabled; persistent interaction failures still fail Maven and CI.

## Deliberately retained existing features

The following existing components remain as small examples but were not expanded:

- TestRail result publishing
- Slack reporting
- Email and parsing utilities
- Optional GitLab CI support

They are not required for the default build. Removing all of them would turn the task into a broad
rewrite; expanding them would exceed the requested portfolio scope. Their presence demonstrates
integration seams, while the README avoids presenting them as production services.

## Deliberately rejected additions

The following were considered unnecessary for this scope and were not implemented:

- Selenium Grid, BrowserStack, Sauce Labs, or a multi-browser matrix
- Docker images, Kubernetes manifests, Terraform, or environment provisioning
- Database assertions, queues/events, contract publishing, or service virtualization
- Performance, security, accessibility, or visual-regression suites
- Secrets-manager integration or organization-specific identity systems
- A Maven archetype, plugin SDK, extension registry, or published framework artifact
- A dashboard, test analytics warehouse, or flaky-test quarantine service
- One hundred percent repository-wide coverage
- Additional abstractions solely to make the repository look larger

These may be valid production needs, but adding them without a real product/team requirement would
be architecture theater rather than evidence of sound judgment.

## Pending commit inventory

This is the explicit inventory for the implementation commit. Every project-owned path currently
intended for that commit maps to a decision above.

### Project positioning and open-source metadata

- `README.md`: reference-project positioning, scope/non-goals, accurate commands, architecture,
  CI behavior, isolation guarantees, inventory, license, and final Playwright companion section.
- `docs/decisions.md`: this decision and scope-control record.
- `LICENSE`: MIT license.
- `pom.xml`: project metadata, Java/dependency upgrades, strict Surefire behavior, and all local
  quality gates.

### CI and dependency maintenance

- `.github/workflows/quality.yml`: required quality, API, and UI jobs with failure evidence.
- `.github/dependabot.yml`: weekly Maven and GitHub Actions updates.
- `.gitlab-ci.yml`: simplified strict equivalent for the pre-existing secondary CI platform.
- `config/checkstyle/checkstyle.xml`: source-style gate owned by the repository.
- `config/spotbugs/exclude.xml`: one narrow, documented dependency-injection false-positive
  exclusion; no package-wide suppression.

### UI isolation and lifecycle

- `BaseConfig.java`: UI plus API environment configuration.
- `DriverManager.java`: thread-bound drivers, fresh sessions, headless support, browser logging,
  and narrow startup synchronization.
- `BaseSetup.java`: per-method setup/teardown and guaranteed driver cleanup.
- `LoginTest.java`, `ProductsTest.java`, `CartTest.java`, and `CheckoutTest.java`: page-object
  initialization adapted to the isolated per-test lifecycle.
- `sanity.xml` and `regression.xml`: four class workers and no blanket retry listener.

### Real API contracts and cleanup

- `ApiClient.java`, `ApiRequestSpecification.java`, `ApiResponse.java`, `ApiClientException.java`,
  and `RestUrlMapper.java`: transport, serialization, defensive response/request handling,
  explicit errors, and real endpoints.
- `AuthRequest.java`, `AuthResponse.java`, `Booking.java`, `BookingDates.java`, and
  `BookingResponse.java`: typed executable contracts.
- `BookingApiClient.java`: domain operations for health, authentication, and booking CRUD.
- `BookingTestDataFactory.java`: unique worker-safe payloads.
- `BookingCleanup.java`: per-test owned-resource registry and visible cleanup failures.
- `ApiBaseTest.java` and `BookingApiContractTest.java`: thread-bound API context and five live
  contract/CRUD scenarios.
- `auth-response.schema.json`, `booking.schema.json`, and `booking-response.schema.json`:
  structural response contracts.
- `api-tests.xml`: real API suite wiring and parallel method workers.

### Unit tests and quality evidence

- `unit.xml`: deterministic default unit suite.
- `ApiRequestSpecificationTest.java`: request-builder behavior.
- `ApiResponseTest.java`: DTO deserialization and malformed/empty body failures.
- `BookingApiClientTest.java`: endpoint/method/auth routing without live network calls.
- `BookingCleanupTest.java`: cleanup ownership, ordering, and failure propagation.
- `BookingTestDataFactoryTest.java`: parallel-safe data generation and update behavior.

### Static-analysis compliance changes

These are bounded corrections surfaced by the new gates, not new product features:

- `SlackReporter.java` and `TestNGSlackReporter.java`: close the properties stream, contain mutable
  static state, remove wildcard imports, and expose narrow accessors.
- `TestInfo.java`: explicit imports and safe bracing.
- `UiBase.java`: explicit Selenium imports, null-safe page-ready comparison, and bounded
  interaction synchronization.
- `CSVReaderUtil.java`: explicit UTF-8 instead of platform-default encoding.
- `EmailUtils.java` and `TestRailAPIClient.java`: explicit imports without behavior expansion.
- `JavaUtils.java`: explicit imports and readable Java 17 switch logic.
- `AllureListener.java`: safe driver lookup and a real text attachment side effect.
- `CartLocators.java` and `ProductsLocators.java`: defensive list views and synchronized logout.
- `TestData.java`: remove the unused placeholder external URL and clarify its UI-only purpose.

### Obsolete code removed

- `Shared.java`: raw shared thread state no longer needed by the isolated lifecycle.
- `CleanUp.java`: static shared placeholder cleanup replaced by `BookingCleanup`.
- `RetryAnalyzer.java` and `RetryListener.java`: blanket retry removed for honest failure
  semantics.
- `SampleApiTest.java`: simulated JSONPlaceholder examples replaced by real contracts.
- `cleanup.xml`: empty placeholder suite replaced by per-test cleanup.

### Explicitly excluded from the implementation commit

- `.gitignore`: it contained pre-existing user edits before this implementation. The working-copy
  exception for `docs/decisions.md` does not need to be committed because the moved file will be
  tracked explicitly; the user-owned ignore policy should be handled separately.
- `STUDY_CHECKLIST.txt`: pre-existing untracked user material unrelated to the project changes.
- Generated `target/`, `allure-results/`, logs, screenshots, browser profiles, and downloaded
  dependencies.

Before committing, the staged path list should be compared with this inventory. Any additional
path is out of scope until it is explained here.

## Verification record

The final implementation was exercised locally with:

| Verification | Result |
|---|---:|
| `mvn clean verify` unit suite | 19 passed |
| JaCoCo API-domain gate | Passed at or above 70% |
| Checkstyle | 0 violations |
| SpotBugs | 0 findings after one narrow documented DI exclusion |
| Live Restful Booker API suite | 5 passed |
| Parallel SauceDemo sanity suite | 14 passed |
| Parallel SauceDemo full regression | 29 passed |
| GitHub Actions, Dependabot, and GitLab YAML parsing | Valid |
