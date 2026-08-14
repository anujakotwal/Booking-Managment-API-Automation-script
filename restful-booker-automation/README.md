# 🚀 Restful Booker API Automation Framework

> **Assessment submission for:** Automation Engineer (2–3 Years Experience)
> **Target API:** [https://restful-booker.herokuapp.com](https://restful-booker.herokuapp.com)

---

## ⚡ Quick Start — Run in 2 Steps

> **Only Java 11+ is required. Maven does NOT need to be installed separately.**
> The Maven Wrapper (`mvnw`) bundled in this project downloads everything automatically.

### Step 1 — Open a terminal inside this folder
```
restful-booker-automation/     ← you must be HERE
├── mvnw                       ← Linux / Mac runner
├── mvnw.cmd                   ← Windows runner
├── run-tests.sh               ← one-click Linux/Mac script
├── run-tests.bat              ← one-click Windows script
├── pom.xml
└── src/
```

### Step 2 — Run the tests

**Linux / Mac:**
```bash
./run-tests.sh
```

**Windows:**
```
run-tests.bat
```

**Or run directly with the wrapper:**
```bash
# Linux / Mac
./mvnw clean test

# Windows
mvnw.cmd clean test
```

> ⚠️ **Common mistake:** Do NOT run from the parent folder. The `pom.xml` is
> inside `restful-booker-automation/` — always open your terminal there.

---

## 📁 Project Structure

```
restful-booker-automation/
│
├── pom.xml                           # Maven build & dependency manifest
├── testng.xml                        # TestNG suite configuration
├── README.md                         # This file
├── .gitignore
│
├── src/test/java/
│   ├── base/
│   │   └── BaseTest.java             # Global @BeforeSuite: auth token, RestAssured setup
│   ├── config/
│   │   └── ConfigReader.java         # Loads config.properties (supports -D system property overrides)
│   ├── constants/
│   │   └── ApiConstants.java         # Endpoints, status codes, header names — no magic strings in tests
│   ├── models/
│   │   ├── AuthRequest.java          # POST /auth request POJO
│   │   ├── AuthResponse.java         # POST /auth response POJO
│   │   ├── Booking.java              # Full booking payload POJO
│   │   └── BookingDates.java         # Nested check-in/check-out dates POJO
│   ├── clients/
│   │   ├── AuthClient.java           # Token generation; getTokenResponse() for negative tests
│   │   └── BookingClient.java        # CRUD calls; *NoAuth variants for unauthenticated negative tests
│   ├── tests/
│   │   ├── AuthenticationTest.java   # Token generation scenarios
│   │   ├── CreateBookingTest.java    # POST /booking — happy path + data variations
│   │   ├── GetBookingTest.java       # GET all, GET by ID, filter by name
│   │   ├── UpdateBookingTest.java    # PUT (full) + PATCH (partial) + no-auth negative
│   │   ├── DeleteBookingTest.java    # DELETE happy path + no-auth negative
│   │   └── NegativeBookingTest.java  # Edge cases: missing fields, bad IDs, no auth
│   └── utils/
│       ├── TestDataGenerator.java    # JavaFaker-based unique data per test run
│       └── RequestSpecificationHelper.java  # Reusable RestAssured spec builders
│
├── src/test/resources/
│   ├── config.properties             # Base URL, credentials, timeouts
│   └── log4j2.xml                    # Structured console + file logging
│
└── .github/workflows/
    └── api-tests.yml                 # GitHub Actions CI (runs on push, PR, daily schedule)
```

---

## 🛠️ Tech Stack

| Tool          | Version  | Purpose                              |
|---------------|----------|--------------------------------------|
| Java          | 11       | Language                             |
| Maven         | 3.x      | Build tool & dependency manager      |
| RestAssured   | 5.4.0    | HTTP API testing DSL                 |
| TestNG        | 7.9.0    | Test execution & lifecycle hooks     |
| Jackson       | 2.16.1   | JSON ↔ POJO serialisation            |
| Lombok        | 1.18.30  | Boilerplate reduction (@Data, @Builder) |
| Allure        | 2.25.0   | Test reports with epics/stories      |
| JavaFaker     | 1.0.2    | Randomised, realistic test data      |
| AssertJ       | 3.25.1   | Fluent, readable assertions          |
| Log4j2 + SLF4J| 2.22.1  | Structured console + file logging    |

---

## ⚙️ Prerequisites

- **Java 11+** — verify with `java -version`
- **Maven 3.6+** — verify with `mvn -version`
- Internet access to `https://restful-booker.herokuapp.com`

---

## ▶️ How to Run

### Run all tests
```bash
mvn clean test
```

### Run a single test class
```bash
mvn clean test -Dtest=CreateBookingTest
```

### Run with a custom base URL
```bash
mvn clean test -Dbase.url=https://restful-booker.herokuapp.com
```

### Generate and open the Allure report
```bash
mvn allure:serve
```

---

## 📊 Test Coverage (35 tests across 6 classes)

| Test Class              | Tests | What It Covers                                         |
|-------------------------|-------|--------------------------------------------------------|
| `AuthenticationTest`    | 4     | Token generation: valid, invalid, empty credentials    |
| `CreateBookingTest`     | 6     | POST /booking: all fields, price, deposit, dates, name |
| `GetBookingTest`        | 5     | GET all; GET by ID; filter by name; 404 for missing ID |
| `UpdateBookingTest`     | 6     | PUT (full replace); PATCH (partial); 403 without auth  |
| `DeleteBookingTest`     | 5     | DELETE happy path; 404 after delete; 403 without auth  |
| `NegativeBookingTest`   | 8     | Edge cases, missing fields, no auth, inverted dates    |
| **Total**               | **34**|                                                        |

---

## ✅ Assessment Requirements Coverage

| Requirement                                          | Status | Where                       |
|------------------------------------------------------|--------|-----------------------------|
| Authenticate and obtain a token                      | ✅     | `AuthenticationTest`        |
| Create booking + assert response matches payload     | ✅     | `CreateBookingTest`         |
| Retrieve created booking + confirm persistence       | ✅     | `GetBookingTest`            |
| Full update (PUT) + verify change                    | ✅     | `UpdateBookingTest`         |
| Partial update (PATCH) + verify change               | ✅     | `UpdateBookingTest`         |
| Delete booking + confirm it no longer exists         | ✅     | `DeleteBookingTest`         |
| ≥2 negative/edge cases with reasoned expectations   | ✅     | `NegativeBookingTest` (×8)  |
| CI workflow (GitHub Actions)                         | ✅     | `.github/workflows/api-tests.yml` |
| Test report (Allure)                                 | ✅     | `pom.xml` + Allure annotations |
| Structured logging                                   | ✅     | Log4j2 + SLF4J              |
| README with how to run + assumptions                 | ✅     | This file                   |

---

## 🏛️ Design Decisions

### Layered Architecture
```
Tests → Clients → RestAssured → API
```
Tests never call RestAssured directly. All HTTP interactions go through typed client classes (`AuthClient`, `BookingClient`). This makes it trivial to add 20 more tests — just use the existing client methods.

### Auth Strategy
Restful Booker accepts **either** a `Cookie: token=<value>` header **or** `Authorization: Basic <base64>`. The public Heroku instance is intermittently fussy about cookie-only auth.

**Solution:** Authenticated calls send both headers. Negative "no auth" tests use dedicated `*NoAuth()` client methods that intentionally omit all credentials.

### Test Independence
Every test creates its own booking data in `@BeforeClass`/as-needed setup. No shared mutable state between test classes. Tests can run in any order.

### Data Generation
JavaFaker generates unique first names, last names, prices, and dates per test run. Tests that need to verify filtering use timestamp-suffixed names (e.g. `FilterFirst_1723542000000`) to guarantee uniqueness.

---

## ⚠️ Known API Quirks & Trade-offs

These are documented decisions rather than bugs in the test suite:

| Observation | Expected Behaviour | Actual API Behaviour | Decision |
|-------------|-------------------|---------------------|----------|
| Empty `firstname` field | 400 Bad Request | 200 OK (accepted) | Assert 200, note as API limitation |
| Inverted dates (checkout < checkin) | 400 Bad Request | 200 OK (accepted) | Assert 200, note as API limitation |
| `DELETE` success status | 204 No Content | 201 Created | Assert 201 as per API apidoc |
| PATCH on non-existent ID | 404 Not Found | 405 Method Not Allowed | Accept 404 or 405 in assertion |
| Token-based auth on Heroku | Cookie-only sufficient | Intermittent failures | Also send Basic auth header |

---

## 🔄 CI/CD Pipeline

`.github/workflows/api-tests.yml` runs on:
- Push to `main` or `develop`
- Pull requests to `main` or `develop`
- Daily at **06:00 UTC**
- Manual `workflow_dispatch`

Artifacts published: Allure results, test logs, Surefire XML reports. Allure HTML report is deployed to GitHub Pages on `main` branch merges.

---

## 🔮 If More Time Were Available

- **Schema validation** using JSON Schema + `rest-assured`'s `matchesJsonSchemaInClasspath()`
- **Parameterised / data-driven** create tests using TestNG `@DataProvider`
- **Contract testing** (Pact) to decouple from live API
- **Environment profiles** (dev/staging/prod) via Maven profiles
