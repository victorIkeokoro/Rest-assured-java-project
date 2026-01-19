# API Test Framework (RestAssured + TestNG)

Portfolio-grade API testing framework demonstrating production-minded patterns for HTTP client abstraction, runtime configuration, contract validation, and CI-friendly reporting.

The suite runs **self-contained by default** (an in-JVM stub server provides deterministic API behavior for local and CI runs), while still supporting execution against a real environment when `FRAMEWORK_BASE_URL` is provided.

## What this repository demonstrates

- **Scenario-driven tests** (business flows + negative coverage) rather than CRUD-only checks
- **Typed API clients** wrapping RestAssured with consistent status verification and retry behavior
- **Contract checks** using JSON Schema validation
- **Failure ergonomics**: last HTTP exchange is attached to the Extent report on test failure
- **CI execution** via GitHub Actions with report publishing

## Running locally

Prerequisites: Java 8+ and Maven 3.x

### Default (self-contained) run

Runs against the local stub server started by the suite bootstrap.

1) Execute:

`mvn test`

2) Open the report:

`target/result/index.html`

### Run against an external environment

Provide a base URL (and optionally an API token). When `FRAMEWORK_BASE_URL` is set, the bootstrap will **not** override it with the stub server.

- `FRAMEWORK_BASE_URL=https://api.your-env.example`
- `FRAMEWORK_API_TOKEN=...` (optional)

Then run:

`mvn test`

## Runtime configuration

Configuration is loaded from (in precedence order):

1) `src/test/resources/config/default.properties`
2) `src/test/resources/config/<env>.properties` (optional)
3) System properties `-Dframework.*`
4) Environment variables `FRAMEWORK_*`

Supported keys:

- `framework.env` / `FRAMEWORK_ENV` (default: `local`)
- `framework.baseUrl` / `FRAMEWORK_BASE_URL` (required unless using stub)
- `framework.apiToken` / `FRAMEWORK_API_TOKEN` (optional)
- `framework.connectTimeoutMs` / `FRAMEWORK_CONNECT_TIMEOUT_MS`
- `framework.socketTimeoutMs` / `FRAMEWORK_SOCKET_TIMEOUT_MS`
- `framework.maxRetries` / `FRAMEWORK_MAX_RETRIES`

## CI/CD

GitHub Actions runs the TestNG suite on push/PR and publishes the HTML report from `target/result`.
To enable report hosting via GitHub Pages, ensure Pages is enabled for the repository.