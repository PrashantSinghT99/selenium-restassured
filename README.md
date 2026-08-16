# SauceDemo Automation Framework

A production-grade Selenium Java automation framework featuring both **Web UI** and **API** test automation, built with industry best practices including Page Object Model, layered architecture, parallel execution, and integrated reporting.

**Target Application:** [SauceDemo](https://www.saucedemo.com/)

---

## Architecture Overview

```
saucedemo-automation/
├── .gitlab-ci.yml                          # CI/CD pipeline (6 stages)
├── pom.xml                                 # Maven build with 20+ dependencies
├── src/
│   ├── main/java/com/saucedemo/
│   │   ├── api/core/                       # REST API client layer
│   │   │   ├── ApiClient.java              # REST-Assured HTTP client
│   │   │   ├── ApiRequestSpecification.java# Fluent request builder
│   │   │   ├── ApiResponse.java            # Response wrapper
│   │   │   ├── ContentType.java            # Content type enum
│   │   │   ├── HttpMethod.java             # HTTP method enum
│   │   │   └── RestUrlMapper.java          # Centralized endpoint URLs
│   │   ├── lib/
│   │   │   ├── base/                       # Core framework classes
│   │   │   │   ├── BaseConfig.java         # Environment configuration
│   │   │   │   ├── BaseSetup.java          # Test lifecycle (setup/teardown)
│   │   │   │   ├── DriverManager.java      # ThreadLocal WebDriver
│   │   │   │   ├── PageBase.java           # PageFactory initializer
│   │   │   │   ├── SlackReporter.java      # Slack webhook reporter
│   │   │   │   ├── TestInfo.java           # Execution summary collector
│   │   │   │   └── UiBase.java             # Common UI interactions
│   │   │   ├── enums/                      # Framework enums
│   │   │   │   ├── ExpectedMessage.java    # Expected assertion messages
│   │   │   │   ├── Shared.java             # ThreadLocal shared state
│   │   │   │   ├── SortOption.java         # Product sort options
│   │   │   │   └── User.java              # Test user credentials
│   │   │   ├── support/                    # Test support classes
│   │   │   │   ├── CleanUp.java            # Post-test resource cleanup
│   │   │   │   └── TestData.java           # Centralized test constants
│   │   │   └── utils/                      # Utility classes
│   │   │       ├── CSVReaderUtil.java       # CSV file reader
│   │   │       ├── EmailUtils.java          # SMTP email sender
│   │   │       ├── GenericUtils.java        # Cookie transformer
│   │   │       ├── JavaUtils.java           # Date/time/regex helpers
│   │   │       ├── JsonUtils.java           # JSON parse/path/serialize
│   │   │       ├── JsoupUtils.java          # HTML document parser
│   │   │       └── Log.java                # Log4j2 wrapper
│   │   ├── listeners/                      # TestNG listeners
│   │   │   ├── AllureListener.java         # Screenshot on failure
│   │   │   ├── ApiLogListener.java         # API test logging + TestRail
│   │   │   ├── RetryAnalyzer.java          # Failed test retry (1x)
│   │   │   ├── RetryListener.java          # Auto-apply retry to all tests
│   │   │   └── TestNGSlackReporter.java    # Slack notification on suite end
│   │   ├── testrail/                       # TestRail integration
│   │   │   ├── TestRail.java               # @TestRail annotation
│   │   │   ├── TestRailAPI.java            # TestRail REST calls
│   │   │   ├── TestRailAPIClient.java      # HTTP client for TestRail v2
│   │   │   ├── TestRailAPIException.java   # Custom exception
│   │   │   └── TestRailResults.java        # Pass/Fail result reporter
│   │   └── web/                            # Web UI automation
│   │       ├── locators/                   # @FindBy page locators
│   │       │   ├── cart/CartLocators.java
│   │       │   ├── checkout/CheckoutLocators.java
│   │       │   ├── login/LoginLocators.java
│   │       │   └── products/ProductsLocators.java
│   │       ├── actions/                    # Page action methods
│   │       │   ├── cart/CartPage.java
│   │       │   ├── checkout/CheckoutPage.java
│   │       │   ├── login/LoginPage.java
│   │       │   └── products/ProductsPage.java
│   │       └── flows/                      # Business flow orchestration
│   │           ├── CheckoutFlow.java
│   │           ├── LoginFlow.java
│   │           └── ShoppingFlow.java
│   ├── main/resources/
│   │   ├── log4j2.xml                      # Console + file logging
│   │   └── slack.properties                # Slack webhook config
│   └── test/
│       ├── java/com/saucedemo/
│       │   ├── api/tests/                  # API test classes
│       │   │   ├── ApiBaseTest.java         # API test base (auth, cleanup)
│       │   │   └── SampleApiTest.java       # 5 sample API tests
│       │   └── web/tests/                  # Web UI test classes
│       │       ├── cart/CartTest.java
│       │       ├── checkout/CheckoutTest.java
│       │       ├── login/LoginTest.java
│       │       └── products/ProductsTest.java
│       └── resources/testng/               # TestNG suite XMLs
│           ├── sanity.xml                   # 14 sanity tests
│           ├── regression.xml               # 29 regression tests
│           ├── api-tests.xml                # 5 API tests
│           └── cleanup.xml                  # Post-run cleanup
```

---

## Layered Architecture

```
┌─────────────────────────────────────────────────┐
│                   TEST LAYER                     │
│   LoginTest · ProductsTest · CartTest · etc.     │
│   SampleApiTest · (your API tests)               │
├─────────────────────────────────────────────────┤
│                   FLOW LAYER                     │
│   LoginFlow · ShoppingFlow · CheckoutFlow        │
│   Orchestrates multi-page business scenarios     │
├─────────────────────────────────────────────────┤
│                  ACTION LAYER                    │
│   LoginPage · ProductsPage · CartPage · etc.     │
│   ApiClient · ApiRequestSpecification            │
├─────────────────────────────────────────────────┤
│                 LOCATOR LAYER                    │
│   LoginLocators · ProductsLocators · etc.        │
│   RestUrlMapper · ContentType · HttpMethod        │
├─────────────────────────────────────────────────┤
│               FRAMEWORK CORE                     │
│   DriverManager · UiBase · PageBase · BaseSetup  │
│   BaseConfig · Shared · TestData · CleanUp       │
├─────────────────────────────────────────────────┤
│              CROSS-CUTTING CONCERNS              │
│   Allure · TestRail · Slack · Retry · Logging    │
└─────────────────────────────────────────────────┘
```

---

## Tech Stack

| Component | Technology | Version |
|---|---|---|
| Language | Java | 11+ |
| Build Tool | Maven | 3.8+ |
| Web Automation | Selenium WebDriver | 4.11.0 |
| API Automation | REST-Assured | 5.3.1 |
| Test Framework | TestNG | 7.8.0 |
| Reporting | Allure | 2.23.0 |
| Logging | Log4j2 | 2.20.0 |
| Test Management | TestRail API | v2 |
| Notifications | Slack Webhook (Block Kit) | 1.16.1 |
| CI/CD | GitLab CI | YAML |
| Data Parsing | Gson, JsonPath, OpenCSV, Jsoup | Latest |

---

## Getting Started

### Prerequisites

- Java 11 or higher
- Maven 3.8+
- Google Chrome (latest)
- ChromeDriver (auto-managed by Selenium 4)

### Clone & Build

```bash
git clone <repository-url>
cd saucedemo-automation
mvn clean compile
```

### Run Tests

```bash
# Sanity suite (14 tests)
mvn clean test -Dtestng.xml=src/test/resources/testng/sanity.xml

# Full regression suite (29 tests)
mvn clean test -Dtestng.xml=src/test/resources/testng/regression.xml

# API tests (5 tests)
mvn clean test -Dtestng.xml=src/test/resources/testng/api-tests.xml

# Run in headless mode
HEADLESS=true mvn clean test -Dtestng.xml=src/test/resources/testng/regression.xml
```

---

## Allure Reports

### Setup

```bash
brew install allure
```

### Generate Report

```bash
mvn clean test -Dtestng.xml=src/test/resources/testng/regression.xml
allure serve allure-results
```

### Report Features

| Feature | Details |
|---|---|
| Screenshots | Captured automatically on test failure |
| Console Logs | Browser console logs attached per test |
| Environment Info | Platform, browser, URL, Java version |
| Step Annotations | `@Step` on actions and flows for traceability |
| Severity Levels | `@Severity` for test prioritization |
| Epic/Feature | `@Epic` and `@Feature` for test organization |

---

## Configuration

All configuration is driven by environment variables with sensible defaults:

| Variable | Default | Description |
|---|---|---|
| `BASE_URL` | `https://www.saucedemo.com/` | Application URL |
| `DEFAULT_USERNAME` | `standard_user` | Login username |
| `DEFAULT_PASSWORD` | `secret_sauce` | Login password |
| `ENVIRONMENT` | `staging` | Environment name |
| `HEADLESS` | `false` | Run Chrome headless |
| `TESTRAIL_URL` | `https://your-org.testrail.net` | TestRail instance |
| `TESTRAIL_USER` | `automation@example.com` | TestRail user |
| `TESTRAIL_PASSWORD` | - | TestRail API key |
| `TESTRAIL_RUN_ID` | `0` | TestRail run ID |
| `SMTP_HOST` | `smtp.example.com` | Email SMTP server |

---

## CI/CD Pipeline (GitLab)

The `.gitlab-ci.yml` defines 6 stages:

```
sanity-tests → regression-tests → api-tests → retest → cleanup
```

| Stage | Trigger | Description |
|---|---|---|
| `sanity-job` | MR without `regression` keyword | Runs 14 sanity tests |
| `regression-job` | MR with `regression` in commit | Full 29-test regression |
| `rerun-failed-tests` | After regression (auto) | Re-executes only failed tests |
| `api-tests-job` | MR with `api` in commit | API test suite |
| `cicd-trigger-job` | `TRIGGER_PIPELINE_JOB=true` | External pipeline trigger |
| `cleanup-job` | Always after MR | Post-test resource cleanup |

All jobs produce `allure-results/` artifacts retained for 15 days.

---

## TestRail Integration

Annotate tests with `@TestRail` to report results automatically:

```java
@Test(description = "Verify login with valid credentials")
@TestRail(testCaseId = {1001, 1002})
public void testValidLogin() {
    // Test implementation
}
```

Results are reported as PASS (status_id=1) or FAIL (status_id=4) with method name, description, and error details.

---

## Slack Notifications

Test results are posted to Slack via webhook with:

- Suite pass/fail status
- Per-class pass/fail breakdown
- Individual test results with retry indicators
- Total duration and branch info
- Configurable: notify on failure only, show failed results only

Configure in `src/main/resources/slack.properties`.

---

## Parallel Execution

Tests run in parallel at the class level with 3 threads (configurable in TestNG XML):

```xml
<suite name="Regression Suite" parallel="classes" thread-count="3">
```

Thread safety is ensured via:
- `ThreadLocal<WebDriver>` in `DriverManager`
- `ThreadLocal` shared state in `Shared` enum
- Independent browser instances per test class

---

## Key Design Patterns

| Pattern | Implementation |
|---|---|
| Page Object Model | Locators separated from actions |
| Fluent Builder | `ApiRequestSpecification` chain |
| Factory | `PageFactory.initElements` in `PageBase` |
| Template Method | `BaseSetup` lifecycle hooks |
| Strategy | `RetryAnalyzer` for retry logic |
| Singleton | `ThreadLocal` driver management |
| Observer | TestNG listeners for events |

---

## Test Coverage

| Module | Tests | Groups |
|---|---|---|
| Login | 8 | sanity, regression |
| Products | 7 | sanity, regression |
| Cart | 7 | sanity, regression |
| Checkout | 7 | sanity, regression |
| API | 5 | api, sanity, regression |
| **Total** | **34** | |

---

## Contributing

1. Create a feature branch from `main`
2. Follow the layered architecture (Locators → Actions → Flows → Tests)
3. Add `@TestRail` annotations for test management
4. Use `@Step` on action/flow methods for Allure traceability
5. Run sanity suite before pushing
6. Submit MR with `regression` in commit message for full validation

---

## Companion Playwright Python Project

For the same quality-engineering principles implemented with a modern Python stack, see the
[Playwright Python Quality Engineering Framework](https://github.com/PrashantSinghT99/playwright-python).
It is a production-style UI, API, contract, and cross-layer automation framework for the
[Restful Booker Platform](https://github.com/mwinteringham/restful-booker-platform), built with
Python, Playwright, pytest, and Pydantic.

Key capabilities include:

- Playwright page objects and API domain clients using `APIRequestContext`
- Typed executable API contracts and validated environment configuration
- UI-to-API booking journeys with isolated, parallel-safe test data
- Explicit opt-in controls for data-changing tests
- Failure screenshots, traces, videos, HTML reports, and JUnit reports
- GitHub Actions quality gates with Ruff, strict mypy, pytest, and coverage enforcement

Together, the Selenium Java and Playwright Python projects demonstrate comparable UI/API test
architecture and CI practices across two technology stacks and target applications.
