# Spring Boot + PIT Mutation Testing Demo

Companion project for the blog post **"Mutation Testing for Java with PIT: Stop
Trusting Your Coverage Numbers"**.

A small Spring Boot REST API (`Product` controller / service / repository) wired
up with [PIT (PITest)](https://pitest.org/) so you can see mutation testing in
action.

## Stack

- Java 21
- Spring Boot 4.1
- JUnit 5 + Mockito + AssertJ
- PIT (`pitest-maven`) behind a Maven profile

> **Note on Java version:** PIT's bytecode analysis does not yet support Java 26
> class files. This project targets Java 21 (LTS) so `mutationCoverage` runs.
> Bump `java.version` once your PIT release supports a newer JDK.

## Run the tests

```bash
./mvnw test
```

## Run mutation testing

PIT is isolated behind the `pitest` profile so normal builds stay fast:

```bash
./mvnw -Ppitest test-compile org.pitest:pitest-maven:mutationCoverage
```

The HTML report lands in `target/pit-reports/`. Open the `index.html` for any
package in a browser.

## Current results

The suite intentionally leaves a few survivors so the report has something to
teach:

```
37 mutations, 34 killed -> 92% mutation score, 92% test strength
```

The three surviving mutants are all `CONDITIONALS_BOUNDARY` mutations on
exact-boundary checks:

| Class / method | Survivor | How to kill it |
| --- | --- | --- |
| `ProductService.applyDiscount` | boundary on `discountPercent > 100` | assert behavior at exactly `100` |
| `ProductService.bulkDiscountRate` | boundary on `quantity < 0` | assert the rate at exactly `0` |
| `ProductService.validate` | boundary on `stockQuantity < 0` | reject (or accept) a product with stock exactly `0` |

Try adding those assertions and watch the score climb. See the blog post for why
chasing 100% is usually not the goal.
