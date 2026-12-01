# e-Nabavke BiH test automation

API and UI tests for the public part of the Bosnia and Herzegovina e-Procurement system.

- API: https://open.ejn.gov.ba (OData, no key needed)
- UI: https://next.ejn.gov.ba

## Stack

Java 17, Maven, JUnit 5, RestAssured, Selenium 4, GitHub Actions

## Requirements

- Java 17 or newer
- Maven
- Google Chrome (the driver is downloaded automatically)

## Running

```
mvn test
```

Tests also run on every push with GitHub Actions.

Tests that reproduce reported bugs are tagged `known-bug` and are skipped by default. To run only them:

```
mvn test -Pknown-bugs
```

## Structure

```
src/test/java/ba/ejn
├── api    API tests
├── ui     UI tests and page objects
└── base   shared setup and config
```

Test scenarios and test cases are in [TEST_CASES.md](TEST_CASES.md), found bugs in [BUGS.md](BUGS.md).

UI tests run in headless Chrome. To watch them in the browser:

```
mvn test -Dheadless=false
```
