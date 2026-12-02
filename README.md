# Request Management API

A backend API for managing business requests, built with Spring Boot and PostgreSQL.

## Current functionality

The API currently provides an endpoint to retrieve all requests:

- `GET /requests` — returns the list of requests stored in PostgreSQL.

Requests currently have an ID, title, status, and description.

## Planned functionality

The planned initial scope is to provide a REST API to:

- Create a request.
- List requests.
- Retrieve a request by its ID.
- Mark a request as completed.

The planned request model includes a title, a description, a status, and creation and update timestamps. The initial workflow will have two statuses: `To do` and `Completed`. A completed request will not be allowed to return to `To do`.

The API will use PostgreSQL for persistence. The first increment will not include a graphical user interface.

## Technology stack

- Java 25
- Spring Boot 4.1.2
- Apache Maven 3.10.0, using the Maven Wrapper
- PostgreSQL 18.7
- SQLFluff, for local SQL syntax checks (PostgreSQL dialect; see .sqlfluff)

## Tests

Unit tests are run during Maven's `test` phase by Maven Surefire. Integration tests are run during Maven's `integration-test` and `verify` phases by Maven Failsafe. Integration tests are in `src/test/java` and use the `*IT` naming convention.

- Run unit tests: `mvn test`
- Run integration tests without unit tests: `mvn verify -DskipUnitTests`
- Run unit tests followed by integration tests: `mvn verify`

On Windows, use `./mvnw.cmd` in place of `mvn` to run these commands with the project Maven Wrapper.
