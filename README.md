# QA reference framework

[![Tests](https://github.com/gdatcu/qa-reference-framework/actions/workflows/tests.yml/badge.svg)](https://github.com/gdatcu/qa-reference-framework/actions/workflows/tests.yml)

How I structure test automation, on a small real target: **Testaurant**, a restaurant ordering
app I built for my courses ([live app](https://apps.qualiadept.eu/testaurant/),
[source](https://github.com/gdatcu/testaurant-qa-playground)). It has a UI with the usual hard
parts (shadow DOM, iframes, drag and drop, late elements, dialogs) and a REST API with an
OpenAPI 3.0 spec.

| Folder | Stack | What it covers |
|---|---|---|
| [`ui-playwright-ts/`](ui-playwright-ts) | Playwright, TypeScript | Ordering flow (search, filter, cart, delivery, coupon, currency) checked against the API; playground pages; data-driven login. Chromium and Firefox. |
| [`api-restassured-java/`](api-restassured-java) | REST Assured, JUnit 5, AssertJ, Java 21 | Health, catalog, pricing against an independent calculation, validation and error codes, admin access, JSON-schema contracts, idempotent checkout. |

## Decisions, and why

- **The API is the oracle for the UI.** UI tests don't hard-code prices or totals: they ask the
  API what the menu and the quote are, then check that the page shows exactly that. When data
  changes, the tests still hold; when the UI and the server disagree, a test fails.
- **An independent price calculation.** `ExpectedPrice` recomputes subtotal, VAT per item and
  delivery from the menu. Asking the server for the expected value would only prove that the
  server agrees with itself.
- **Wait for the cause, never for time.** There is no `sleep` anywhere. Each UI action waits for
  the response it triggered (`waitForResponse`), and assertions are web-first (`expect(...).toBeEnabled()`).
- **No retries.** A flaky test is a bug, in the test or in the app. Retrying hides it.
- **Page objects with fixtures.** Tests read as behaviour (`shop.add('Margherita Pizza', 2)`);
  selectors live in one place and prefer what a user sees (labels, roles, headings).
- **Money is `BigDecimal`**, compared to the cent. Never `double`.
- **Hermetic tests.** Third-party analytics is blocked in the UI tests, so test runs neither depend
  on Google nor show up in the app's visitor numbers.
- **Data-driven where the logic is a table.** Login cases live in `tests/data/login-cases.json`;
  pricing and validation cases are JUnit parameterized tests.
- **Known bugs are tests, not comments.** Tests for open bugs are tagged `known-issue`. They are left
  out of the main run and run in their own job that is allowed to fail. When one passes, the bug
  is fixed: remove the tag.
- **Tests that change data never touch shared data.** The checkout test places an order and lowers
  the stock, so it is tagged `writes`. Locally it is opt-in; in CI it runs on every push against
  the job's own copy of the app.

## Findings in the app under test

Found while writing these tests. Each one has a test in
[`KnownIssuesTest`](api-restassured-java/src/test/java/eu/qualiadept/testaurant/KnownIssuesTest.java).

| Finding | Expected (spec / rule) | Actual |
|---|---|---|
| Menu numbers are strings | `id`, `price`, `vat_rate`, `stock` are numbers (OpenAPI `MenuItem`) | `"price": "28.00"`, `"stock": "43"` |
| Unknown delivery method accepted | `deliveryMethod` is `pickup` or `delivery`; anything else is refused | `"drone"` is priced as pickup, HTTP 200 |
| VAT ignores the coupon | VAT is charged on the amount after the discount | VAT is calculated on the subtotal before the discount |

## Run it

UI (Node 22+):

```bash
cd ui-playwright-ts
npm install
npx playwright install chromium firefox
npx playwright test            # all tests, both browsers
npx playwright test --ui       # interactive
npx playwright show-report     # HTML report, with traces of failures
```

API (Java 21, Maven):

```bash
cd api-restassured-java
mvn test                                         # default run
mvn test -Dgroups=known-issue -DexcludedGroups=  # the open bugs (these fail)
mvn test -Dgroups=writes -DexcludedGroups=       # places a real order
```

Another copy of the app: `BASE_URL=http://localhost:8080/testaurant/ npx playwright test`, or
`mvn test -DbaseUrl=http://localhost:8080/testaurant`.

## CI

[`.github/workflows/tests.yml`](.github/workflows/tests.yml) runs on every push and pull request,
and weekly, so a change in the app shows up even when this repo doesn't change:

1. **UI**: type check, then Playwright in Chromium and Firefox. The HTML report, traces and videos
   of failures are kept for 14 days.
2. **API**: the default Maven run, with Surefire reports.
3. **Checkout**: the `writes` tests.
4. **Known issues**: the `known-issue` tests, allowed to fail.
5. **Live app**: weekly and on demand, the API tests against apps.qualiadept.eu. Reported, never
   blocking.

**Each job tests its own copy of the app.** [`.github/actions/testaurant`](.github/actions/testaurant)
checks out [testaurant-qa-playground](https://github.com/gdatcu/testaurant-qa-playground), loads its
`seed.sql` (plus the exchange rates and photos the live copy has, in `ci-data.sql`) into the MySQL
server of the CI machine, and serves it with PHP's built-in server at `http://127.0.0.1:8080/testaurant/`.
Why: the live copy is on shared hosting whose bot protection sometimes answers CI machines with a
challenge page or 403 instead of the app. With a local copy, a red run means a real failure, every
run starts from the same data, and the checkout test can run every time.

The jobs run in parallel. Each one writes a pass/fail table to the run's summary and keeps the app's
PHP log. Dependabot proposes monthly updates for npm, Maven and the GitHub Actions.

---

George Datcu · [georgedatcu.com](https://georgedatcu.com) · QA automation engineer and trainer
