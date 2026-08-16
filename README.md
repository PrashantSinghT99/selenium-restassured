# Selenium Java Quality Engineering Reference Project

[![Quality Engineering CI](https://github.com/PrashantSinghT99/selenium-restassured-framework/actions/workflows/quality.yml/badge.svg)](https://github.com/PrashantSinghT99/selenium-restassured-framework/actions/workflows/quality.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A portfolio reference implementation built with Java 17, Selenium, REST Assured, TestNG,
Maven, and executable JSON contracts. It is not presented as a drop-in production framework.
Its purpose is to demonstrate how a senior SDET or test architect can reason about layered
automation, risk-based suites, isolated parallel execution, test-data ownership, observability,
and CI quality gates.

The UI target is [SauceDemo](https://www.saucedemo.com/). The API target is the public
[Restful Booker API](https://restful-booker.herokuapp.com), which provides real auth and booking
CRUD behavior for test-automation practice.

## Scope and non-goals

This repository intentionally demonstrates selected engineering decisions on public practice
systems. It is not a universal automation platform, a Maven library intended for publication,
or evidence of operating a production test service at organizational scale.

Included because they make architectural decisions executable:

- Layered UI and API examples with clear ownership boundaries
- Parallel-session and test-data isolation
- Failure propagation, cleanup behavior, contracts, and CI gates
- Small optional examples of reporting and test-management integration

Deliberately outside scope:

- Selenium Grid/cloud-provider orchestration and a large browser/OS matrix
- Docker/Kubernetes infrastructure, environment provisioning, or secrets-management platforms
- Database validation, message queues, service virtualization, performance, security, visual,
  or accessibility testing
- A plugin system, framework distribution model, compatibility guarantees, or production SLAs
- Artificially high whole-repository coverage for browser/page-object code

The project favors a coherent demonstration over adding every possible testing feature. The
reasoning and trade-offs are recorded in [docs/decisions.md](docs/decisions.md).

## Demonstrated design capabilities

- Layered UI automation: locators, page actions, reusable business flows, and tests
- One fresh Chrome session and temporary browser profile per UI test
- Four parallel UI class workers with thread-bound WebDriver instances
- Serialized Selenium Manager startup to prevent parallel Windows driver-extraction races
- Real API authentication, booking CRUD, typed Java records, and JSON Schema validation
- Unique booking data per API test and per-test cleanup of owned resources
- TestNG configuration and test failures propagated to Maven without ignored failures or retries
- Unit tests plus JaCoCo coverage, Checkstyle, SpotBugs, and Maven Enforcer gates
- Allure HTTP evidence, browser screenshots/console logs, Log4j2, and optional TestRail reporting
- GitHub Actions jobs for quality gates, API contracts, and headless UI sanity tests
- Weekly Maven and GitHub Actions dependency updates through Dependabot

## Architecture

```text
src/main/java/com/saucedemo/
|-- api/
|   |-- booking/       # Restful Booker domain client, test-data factory, cleanup
|   |-- contracts/     # Auth, booking, and date DTO records
|   `-- core/          # HTTP transport, request builder, response mapping, endpoints
|-- lib/base/          # Configuration, per-test lifecycle, driver management
|-- listeners/         # Allure, API logging, Slack, optional TestRail reporting
|-- testrail/          # TestRail API integration
`-- web/
    |-- locators/      # Page locators
    |-- actions/       # Page-level behavior
    `-- flows/         # Business journeys and assertions

src/test/
|-- java/com/saucedemo/
|   |-- unit/          # Fast isolated unit tests
|   |-- api/tests/     # Live API contract and CRUD tests
|   `-- web/tests/     # Login, products, cart, and checkout tests
`-- resources/
    |-- schemas/       # Executable JSON Schemas
    `-- testng/        # Unit, API, sanity, and regression suites
```

Each API test worker owns this lifecycle:

```text
authenticate -> create unique booking -> validate DTO/schema -> test behavior -> delete owned booking
```

Cleanup failures are TestNG configuration failures, so they also fail Maven and CI.

## Technology

| Area | Technology |
|---|---|
| Runtime | Java 17, Maven 3.9+ |
| UI | Selenium 4.47.0, Chrome, Page Object/Flow layers |
| API | REST Assured 6.0.1, Jackson 2.22.1, JSON Schema |
| Test/reporting | TestNG 7.12.0, Allure 2.35.4, Log4j2 2.26.1 |
| Quality | Surefire 3.5.6, JaCoCo 0.8.15, Checkstyle, SpotBugs, Enforcer |
| CI | GitHub Actions; optional equivalent GitLab CI configuration |

## Prerequisites

- JDK 17 or newer
- Maven 3.9 or newer
- Current Google Chrome for UI suites
- Network access to the selected UI/API targets

Selenium Manager resolves the compatible ChromeDriver automatically.

## Run locally

The default build is the fast, deterministic quality gate:

```bash
mvn clean verify
```

It runs 19 unit-test invocations and then enforces API-domain coverage of at least 70%,
Checkstyle, SpotBugs, Java/Maven versions, and duplicate dependency declarations.

Run live integration suites separately:

```bash
# Five Restful Booker contract/CRUD tests
mvn clean test -Dtestng.xml=src/test/resources/testng/api-tests.xml

# Fourteen risk-based UI sanity tests
mvn clean test -Dtestng.xml=src/test/resources/testng/sanity.xml

# All twenty-nine UI tests
mvn clean test -Dtestng.xml=src/test/resources/testng/regression.xml
```

For PowerShell, quote the Maven property argument if your shell treats it specially:

```powershell
mvn clean test "-Dtestng.xml=src/test/resources/testng/sanity.xml"
```

Run Chrome headlessly by setting `HEADLESS=true` in the environment.

## Configuration

| Variable | Default | Purpose |
|---|---|---|
| `BASE_URL` | `https://www.saucedemo.com/` | UI target |
| `SAUCE_USERNAME` | `standard_user` | Default UI user |
| `SAUCE_PASSWORD` | `secret_sauce` | Default UI password |
| `API_BASE_URL` | `https://restful-booker.herokuapp.com` | API target |
| `API_USERNAME` | `admin` | Restful Booker API user |
| `API_PASSWORD` | `password123` | Restful Booker API password |
| `TEST_ENV` | `default` | Environment label in logs/reports |
| `HEADLESS` | unset | Set to `true` for headless Chrome |
| `TESTRAIL_RUN_ID` | `0` | Non-zero enables TestRail result publishing |
| `TESTRAIL_URL` / `TESTRAIL_USER` / `TESTRAIL_PASSWORD` | unset | TestRail connection |

Do not commit real environment credentials. Configure secrets in the CI environment.

## Failure and isolation guarantees

- Surefire has `testFailureIgnore=false`; no suite uses automatic retry listeners.
- Assertions, exceptions, setup failures, teardown failures, and cleanup failures produce a
  non-zero Maven exit code.
- UI suites parallelize classes, while each test method creates and closes its own browser.
- WebDriver is stored in `ThreadLocal`; no cookies, storage, session, or page state is reused.
- API methods can run in parallel; each gets a thread-bound client, auth token, cleanup registry,
  and UUID-based booking payload.
- Only resources created by the current test are registered and deleted.

## CI and evidence

`.github/workflows/quality.yml` runs on pushes and pull requests to `main`:

| Required job | Command | Evidence retained for 14 days |
|---|---|---|
| Unit, coverage and static analysis | `mvn verify` | Surefire, JaCoCo, Checkstyle, SpotBugs |
| Restful Booker API contracts | API TestNG suite | Surefire and Allure HTTP attachments |
| SauceDemo UI sanity | headless sanity suite | Surefire, Allure, logs, screenshots |

All report uploads use `if: always()` so debugging evidence remains available when a job fails.
Branch protection should require all three jobs before merging.

## Test inventory

| Scope | Tests/invocations |
|---|---:|
| Unit | 19 |
| UI login | 7 |
| UI products | 9 |
| UI cart | 5 |
| UI checkout | 8 |
| API contracts and CRUD | 5 |
| Total | 53 |

## Reports and optional integrations

Allure result files are written to `allure-results/`. After a test run, use an installed Allure
CLI to open them:

```bash
allure serve allure-results
```

TestRail publishing remains disabled unless `TESTRAIL_RUN_ID` is non-zero and credentials are
provided. Slack settings are in `src/main/resources/slack.properties`; keep webhook secrets in
environment/CI secret storage.

## Contributing and license

Run `mvn clean verify` and the affected live suite before opening a pull request. Add contracts,
schemas, tests, and explicit cleanup whenever a new API resource is introduced. Add UI behavior
through the locator -> action -> flow -> test layers.

This project is open source under the [MIT License](LICENSE).

## Companion Playwright Python Project

For the same quality-engineering principles in a modern Python stack, see the
[Playwright Python Quality Engineering Framework](https://github.com/PrashantSinghT99/playwright-python).
It covers UI, API, executable contracts, cross-layer journeys, isolated parallel data, rich
failure evidence, and CI gates with Python, Playwright, pytest, Pydantic, Ruff, and mypy.

Together, the Selenium Java and Playwright Python projects demonstrate comparable quality
engineering decisions across two technology stacks without taking focus away from this project.
