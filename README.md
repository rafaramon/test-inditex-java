# Prices API (Technical test)

> Technical test for a job interview with GFT for a position at Inditex, December 2026.
> The original statement is in [TEST-DESCRIPTION.txt](TEST-DESCRIPTION.txt).
> Developed with the assistance of [Claude Code](https://claude.com/claude-code), see [AI assistance](#ai-assistance).

REST service that returns the final price (PVP) and the price list to apply to a brand product at a given date.
When several price lists overlap, the one with the highest priority wins.

Built with Java 21, Spring Boot 4.2.0, Gradle (Groovy DSL), Spring Data JPA, an in-memory H2 database and JWT api-key security.

## Requirements

- JDK 21 (the Gradle wrapper downloads everything else)
- Docker (optional)

## Run

```bash
./gradlew bootRun
```

Or with Docker:

```bash
docker build -t prices-api .
```

```bash
docker run --rm -p 8080:8080 prices-api
```

### With make

The `Makefile` wraps the same commands:

| Target              | What it does                                         |
|---------------------|------------------------------------------------------|
| `make run`          | Runs the application locally with Gradle             |
| `make docker-build` | Builds the `prices-api` Docker image                 |
| `make docker-run`   | Builds the image and runs it in a container          |
| `make` / `make help`| Lists the targets                                    |

`PORT` (default 8080) and `API_KEY_SECRET` can be passed to `run` and `docker-run`:

```bash
make docker-run PORT=9090 API_KEY_SECRET=<your-secret>
```

The database is created and loaded at startup from `src/main/resources/schema.sql` and `data.sql` with the sample data of the exercise.

## Use

Every request needs an api-key: a JWT signed with HS256, sent as a bearer token.
This demo api-key is signed with the local development secret and expires in 2100:

```
eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJkZW1vLWNsaWVudCIsImlhdCI6MTc2NTY3MDQwMCwiZXhwIjo0MTAyNDQ0ODAwfQ.JELangMiZkpAJF0DvSU5X6IxSNO46odrE8O0gSTYPsc
```

```bash
curl -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJkZW1vLWNsaWVudCIsImlhdCI6MTc2NTY3MDQwMCwiZXhwIjo0MTAyNDQ0ODAwfQ.JELangMiZkpAJF0DvSU5X6IxSNO46odrE8O0gSTYPsc" "http://localhost:8080/api/v1/prices?applicationDate=2020-06-14T16:00:00&productId=35455&brandId=1"
```

```json
{
  "productId": 35455,
  "brandId": 1,
  "priceList": 2,
  "startDate": "2020-06-14T15:00:00",
  "endDate": "2020-06-14T18:30:00",
  "price": 25.45,
  "currency": "EUR"
}
```

| Status | When                                                                    |
|--------|-------------------------------------------------------------------------|
| 200    | A price applies                                                         |
| 400    | A parameter is missing, malformed, or an identifier is lower than 1     |
| 401    | The api-key is missing, has an invalid signature or has expired         |
| 404    | No price applies to the product of the brand at the given date          |

Errors are returned as [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) problem details (`application/problem+json`).

### Swagger UI

Open http://localhost:8080/swagger-ui.html, click **Authorize** and paste the api-key.
The raw OpenAPI document is at http://localhost:8080/v3/api-docs.

### Signing secret

The signing secret is read from the `API_KEY_SECRET` environment variable (at least 32 bytes).
Without it, the local development secret in `application.yml` is used, which is the one that signed the demo api-key.
Always set your own secret outside a local environment:

```bash
docker run --rm -p 8080:8080 -e API_KEY_SECRET=<your-secret> prices-api
```

### Generating api-keys

`scripts/generate-api-key.sh` signs a new api-key with `openssl`, using `API_KEY_SECRET` or, when it is not set, the local development secret, exactly like the application:

```bash
scripts/generate-api-key.sh
```

The optional arguments are the subject (default `demo-client`) and the validity in seconds (default 3600):

```bash
scripts/generate-api-key.sh reviewer 86400
```

To call an instance started with its own secret, sign with the same one:

```bash
API_KEY_SECRET=<your-secret> scripts/generate-api-key.sh
```

An api-key is only accepted by an instance that uses the secret it was signed with, so the demo api-key above does not work once `API_KEY_SECRET` is set.

## Test

The tests are split into four [Gradle JVM test suites](https://docs.gradle.org/current/userguide/jvm_test_suite_plugin.html), each with its own source set, dependencies and task:

```bash
./gradlew archTest         # architecture rules on the production classes
./gradlew test             # unit tests, no Spring context
./gradlew integrationTest  # Spring slices against H2 and MockMvc
./gradlew acceptanceTest   # Karate features against the running server
./gradlew check            # the four suites, in that order
```

| Suite       | Source set            | Class / file                           | What it covers                                                         |
|-------------|-----------------------|----------------------------------------|------------------------------------------------------------------------|
| Arch        | `src/archTest`        | `HexagonalArchitectureTest` (ArchUnit) | Dependency direction between layers, framework-free core               |
| Unit        | `src/test`            | `PriceTest`, `DateRangeTest`           | Validation of the price and its value objects                          |
| Unit        | `src/test`            | `FindApplicablePriceTest`              | Priority rule and price not found                                      |
| Integration | `src/integrationTest` | `PriceQueryTest` (`@DataJpaTest`)      | Query on H2, inclusive date ranges, mapping to the domain              |
| Integration | `src/integrationTest` | `PriceControllerTest` (`@WebMvcTest`)  | HTTP contract and error handling (400, 404)                            |
| Acceptance  | `src/acceptanceTest`  | `PricesE2ETest` + `karate/*.feature`   | The 5 requested cases plus 404, 400 and 401 against the running server |

Test data shared between the unit and integration suites, such as `PriceMother`, lives in `src/testFixtures`.
The architecture suite does not see it, so ArchUnit only analyzes production classes.

The acceptance tests start the application on a random port and run the [Karate](https://karatelabs.io) features against it over real HTTP, with JWT api-keys signed at runtime.
The HTML report is written to `build/karate-reports/karate-summary.html`.

The 5 requested cases (product 35455, brand 1):

| Test | Application date  | Expected price list | Expected price |
|------|-------------------|---------------------|----------------|
| 1    | 2020-06-14 10:00  | 1                   | 35.50 EUR      |
| 2    | 2020-06-14 16:00  | 2                   | 25.45 EUR      |
| 3    | 2020-06-14 21:00  | 1                   | 35.50 EUR      |
| 4    | 2020-06-15 10:00  | 3                   | 30.50 EUR      |
| 5    | 2020-06-16 21:00  | 4                   | 38.95 EUR      |

## Design

### Hexagonal architecture

Each layer is organized by aggregate (`price`) and the infrastructure by technology:

```
com.inditex.prices
├── domain
│   ├── price
│   │   ├── Price                       Aggregate, validated on construction
│   │   ├── valueobject                 BrandId, ProductId, PriceList, Priority, Money
│   │   ├── exception                   Validation errors and PriceNotFoundException
│   │   └── repository                  PriceQueryRepository (port)
│   └── shared
│       ├── valueobject                 DateRange
│       └── exception                   InvalidDateRangeException
├── application
│   └── price                           ApplicablePriceFinder: picks the highest priority valid price
└── infrastructure
    ├── rest                            PriceController, RestExceptionHandler
    │   └── dto                         PriceResponse
    ├── persistence
    │   └── jpa                         PriceQueryJpaAdapter and its Spring configuration
    │       ├── entity                  PriceEntity
    │       └── repository              PriceEntityRepository (Spring Data)
    └── config                          Use case wiring, security and OpenAPI info
```

- Dependencies only point inwards and the domain only depends on the JDK. `HexagonalArchitectureTest` fails the build otherwise.
- The port lives in the domain, next to the aggregate it persists. Use cases are plain classes named after what they do, and the REST adapter calls them directly.
- Every attribute is a value object that validates itself, so an invalid `Price` cannot exist.
- `domain` and `application` do not depend on Spring or Jakarta: `PriceServicesConfiguration` and `PersistenceJpaConfiguration` register the use case and the adapter as beans.
- Reads and writes get separate ports. Only reads exist today, so the only port is `PriceQueryRepository`, and its adapter runs in a read-only transaction. A `PriceRepository` for writes will join it when a use case needs to change prices.
- The query repository returns every price valid at the date and the use case applies the priority rule, so the business rule lives in the core and is unit tested.

### API documentation

The OpenAPI document is generated from the code by springdoc and served at `/v3/api-docs`, so it always matches the implementation.
`OpenApiConfiguration` declares the API info and the bearer JWT security scheme, and `PriceController` documents its responses.

### Data model

The `PRICES` table follows the exercise, with an `ID` surrogate key and an index on `(BRAND_ID, PRODUCT_ID, START_DATE, END_DATE)`.
Dates are `TIMESTAMP` without time zone and are exchanged as ISO-8601 local date-times (`2020-06-14T10:00:00`), as in the sample data.
Prices are `DECIMAL(10, 2)` mapped to `BigDecimal`.

## AI assistance

This project was developed with the support of [Claude Code](https://claude.com/claude-code), Anthropic's AI coding assistant.

- The design decisions (hexagonal architecture, test strategy, security approach) were mine; Claude Code helped implement, refactor and document them.
- Every change was reviewed before being committed, and the build only passes when the four test suites and the architecture rules pass.
- All commits were made by me after reviewing the changes.
