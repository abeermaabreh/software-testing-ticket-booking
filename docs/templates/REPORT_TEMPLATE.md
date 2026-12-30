# Software Testing Semester Project Report

## Cover Information

- Course: Software Testing (2010031410)
- Milestone: Milestone 2 (Final Cumulative Report)
- Group number: 2
- Student names and IDs:
  1. Dana Mohammad Asad (2332838)
  2. Abeer Alaa Maabreh (2338150)
- Repository URL: https://github.com/abeermaabreh/software-testing-ticket-booking
- Final commit hash: 5af6d850e0c4ac3231a42b92019e26c94fd1d3d1

## 1. System and Test Scope

This cumulative report covers both Milestone 1 and Milestone 2 of the Ticket Booking System.

In **Milestone 1**, the implemented scope covered unit testing `BookingManager` for ticket booking validation, total charge calculation, event availability checks, payment gateway invocation, booking persistence, and confirmation notifications, including boundary value tests (`1` and `5` tickets) and constructor `null`-dependency checks (`IPaymentGateway`, `IEventRepository`, `INotificationService`).

In **Milestone 2**, the system was extended with customer discount logic (`CustomerType` and `DiscountCalculator`), extended `BookingRequest` fields (`customerType`, `totalOrdersInLastYear`, and `subscribedToNewsletter`), and discounted payment calculation in `BookingManager`. The Milestone 2 test scope includes Input Space Partitioning (ISP), constraint and infeasibility modeling, a 10-row feasible pair-wise JUnit 5 parameterized test suite in `DiscountCalculatorTest`, focused boundary/invalid/cap tests, and updated `BookingManagerTest` verification (including an explicit test with extended customer attributes). All 36 automated JUnit 5 / Mockito tests pass (`mvn test`: 36 run, 0 failures, 0 errors, 0 skipped).

Real external services (`IPaymentGateway`, `IEventRepository`, `INotificationService`), databases, REST APIs, GUIs, and exhaustive Cartesian-product suites remain intentionally out of scope.

## 2. Milestone 1 & 2: Design and Testability

`BookingManager` separates booking orchestration and validation rules from external side effects by depending on `IPaymentGateway`, `IEventRepository`, and `INotificationService` interfaces rather than concrete implementations. Constructor dependency injection makes the class straightforward to test in isolation: tests can pass Mockito mocks (or `null` when testing constructor guard clauses) and use JUnit 5 `@BeforeEach` to reset fresh mocks and a clean `BookingManager` instance before each test without hitting real networks, databases, or notification providers.

### How Milestone 2 Extends the Booking Workflow

Milestone 2 preserves all Milestone 1 classes and the original 4-argument `BookingRequest` constructor (defaulting to `CustomerType.NEW`, `0` orders, and `false` newsletter subscription) while adding a 7-argument constructor carrying `customerType`, `totalOrdersInLastYear`, and `subscribedToNewsletter`.

Before invoking `IPaymentGateway.processPayment(...)`, `BookingManager` delegates discount computation to `DiscountCalculator` and applies integer division:

- `subtotalInCents = ticketQuantity * pricePerTicketInCents`
- `discountInCents = (subtotalInCents * discountPercentage) / 100`
- `finalAmountInCents = subtotalInCents - discountInCents`

The calculated `finalAmountInCents` is passed to `IPaymentGateway.processPayment(...)` instead of the undiscounted subtotal. Existing Milestone 1 workflow behaviors (invalid requests rejected before dependency calls, sold-out events skipping payment, failed payments skipping booking save and notification) remain unchanged.

## 3. Milestone 1: TDD Evidence

### Behavior 1

- Red commit: a074127d9cb3ce493f1e6e799fea80db2acbedcf
- Green commit: c45685d3d46b3925cc92319c5eadf42ba907f193
- Refactor commit, if applicable: f8dadab
- Short explanation: Added a test expecting rejection of a `null` `BookingRequest` (Red), implemented the `null` booking request check so it passes (Green), and extracted shared mock setup into `@BeforeEach` (Refactor).

### Behavior 2

- Red commit: 853d5cc
- Green commit: 7d42b16
- Refactor commit, if applicable: f8dadab
- Short explanation: Added a failing constructor test for a `null` payment gateway (Red), added constructor `null` validation so it passes (Green), and cleaned up repeated mock initialization in `@BeforeEach` (Refactor).

## 4. Limitation of Mocking

Mocked dependencies verify interactions and return canned responses rather than real implementations, so tests can pass even when a mock's stubbed behavior or method signature drifts from real production behavior or integration edge cases.

## 5. Milestone 2: Input Space Model

`DiscountCalculator.calculateDiscount(customerType, totalOrdersInLastYear, subscribedToNewsletter)` applies the following rules:

- Base discount for every valid customer: `5%`
- Customer-type bonus: `NEW` (`0%`), `REGULAR` (`3%`), `PREMIUM` (`5%`)
- Order-count loyalty bonus: `10` or more orders in the last year (`+5%`)
- Newsletter subscription bonus: `true` (`+2%`), `false` (`0%`)
- Maximum cap: final discount cannot exceed `15%`

Using Input Space Partitioning (ISP), the three input characteristics are partitioned into disjoint and complete blocks:

| Characteristic | Block ID | Partition / Value | Validity |
| :--- | :--- | :--- | :--- |
| `customerType` | `C1` | `NEW` | Valid |
| `customerType` | `C2` | `REGULAR` | Valid |
| `customerType` | `C3` | `PREMIUM` | Valid |
| `customerType` | `C4` | `null` | Invalid (`IllegalArgumentException`) |
| `totalOrdersInLastYear` | `O1` | `< 0` | Invalid (`IllegalArgumentException`) |
| `totalOrdersInLastYear` | `O2` | `0–9` | Valid |
| `totalOrdersInLastYear` | `O3` | `>= 10` | Valid |
| `subscribedToNewsletter` | `N1` | `true` | Valid |
| `subscribedToNewsletter` | `N2` | `false` | Valid |

Every possible input value falls into exactly one block per characteristic (disjointness and completeness).

## 6. Constraints and Infeasible Combinations

- **Infeasible valid-block combination (`C1 + O3`):** `NEW` customers cannot have `10` or more orders in the last year. `DiscountCalculator` rejects `(NEW, >= 10, *)` by throwing `IllegalArgumentException`. This is verified by the focused test `newCustomerWithTenOrders()`.
- **Invalid `customerType` (`C4`):** A `null` customer type throws `IllegalArgumentException`, tested separately in `nullCustomerType()`.
- **Invalid `totalOrdersInLastYear` (`O1`):** A negative order count throws `IllegalArgumentException`, tested separately in `negativeOrderCount()`.
- **Loyalty boundary (`O2` vs. `O3`):** `9` orders must not trigger the 5% loyalty bonus, whereas `10` orders must. Verified by `nineOrdersShouldNotReceiveLoyaltyBonus()` (`REGULAR`, `9`, `false` -> `8%`).
- **Discount cap (`15%`):** Raw sums exceeding `15%` (`REGULAR`, `10`, `true` = `17%`; `PREMIUM`, `10`, `true` = `17%`) are capped at `15%`. Verified both in the parameterized test and in `maximumDiscountShouldNotExceedFifteenPercent()`.

## 7. Pair-Wise Test Set

Across the valid blocks (`C1..C3`, `O2..O3`, `N1..N2`), the full Cartesian product has `3 × 2 × 2 = 12` rows. Excluding the 2 infeasible rows (`NEW` + `>= 10` with `true` and `false`) leaves **10 feasible rows**, all automated in one JUnit 5 `@ParameterizedTest` (`pairWiseDiscountTests`) backed by `discountTestCases()`:

| Row | `customerType` | `totalOrdersInLastYear` | `subscribedToNewsletter` | Raw % | Expected % |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | `NEW` (`C1`) | `0` (`O2`) | `true` (`N1`) | `5 + 0 + 0 + 2 = 7%` | `7` |
| 2 | `NEW` (`C1`) | `0` (`O2`) | `false` (`N2`) | `5 + 0 + 0 + 0 = 5%` | `5` |
| 3 | `REGULAR` (`C2`) | `0` (`O2`) | `true` (`N1`) | `5 + 3 + 0 + 2 = 10%` | `10` |
| 4 | `REGULAR` (`C2`) | `0` (`O2`) | `false` (`N2`) | `5 + 3 + 0 + 0 = 8%` | `8` |
| 5 | `REGULAR` (`C2`) | `10` (`O3`) | `true` (`N1`) | `5 + 3 + 5 + 2 = 15%` | `15` |
| 6 | `REGULAR` (`C2`) | `10` (`O3`) | `false` (`N2`) | `5 + 3 + 5 + 0 = 13%` | `13` |
| 7 | `PREMIUM` (`C3`) | `0` (`O2`) | `true` (`N1`) | `5 + 5 + 0 + 2 = 12%` | `12` |
| 8 | `PREMIUM` (`C3`) | `0` (`O2`) | `false` (`N2`) | `5 + 5 + 0 + 0 = 10%` | `10` |
| 9 | `PREMIUM` (`C3`) | `10` (`O3`) | `true` (`N1`) | `5 + 5 + 5 + 2 = 17%` | `15` (capped) |
| 10 | `PREMIUM` (`C3`) | `10` (`O3`) | `false` (`N2`) | `5 + 5 + 5 + 0 = 15%` | `15` |

**Coverage justification:** Every feasible pair of valid blocks is covered:
- `(CustomerType, OrderBand)`: `(NEW, 0–9)`, `(REGULAR, 0–9)`, `(REGULAR, >= 10)`, `(PREMIUM, 0–9)`, `(PREMIUM, >= 10)` — with `(NEW, >= 10)` excluded as infeasible.
- `(CustomerType, Newsletter)`: all 6 pairs (`NEW/REGULAR/PREMIUM × true/false`).
- `(OrderBand, Newsletter)`: all 4 pairs (`0–9/>= 10 × true/false`).

In addition, `BookingManagerTest.discountedFinalAmountIsPassedToPaymentGateway()` verifies end-to-end discount wiring for a `REGULAR` customer with `3` orders and newsletter subscription (`subtotal = 10000` cents, `10%` discount, `finalAmountInCents = 9000` passed to `IPaymentGateway.processPayment(9000)`).

## 8. Limitation of Pair-Wise Testing

Pair-wise (2-way) testing guarantees coverage of every valid pair of input blocks, which keeps test suites concise, but it does not guarantee detection of faults triggered only by specific 3-way (or higher-order) interactions among parameters, nor does it automatically test boundary values inside a partition (such as `9` vs. `10` orders) or negative/null invalid inputs. For this reason, our suite supplements the pair-wise parameterized test with dedicated focused tests for invalid inputs, the infeasible `NEW` + `>= 10` rule, the `9`-order loyalty boundary, and the `15%` discount cap.

## 9. Team Contribution Matrix

*See completed `TEAM_CONTRIBUTION_MATRIX.md`.*

## Appendix A: AI Use Log

*See completed `AI_USE_LOG.md`.*