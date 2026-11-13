# Request Management API

A backend API for creating and managing business requests.

## Project status

The Spring Boot project skeleton is in place. The application context loads successfully with PostgreSQL. Request management endpoints and persistence behavior are not implemented yet.

## Planned scope

The first increment is planned to provide a REST API to:

- Create a request.
- List requests.
- Retrieve a request by its ID.
- Mark a request as completed.

Each request is planned to have a title, a description, a status, and creation and update timestamps. The initial workflow will have two statuses: `To do` and `Completed`. A completed request will not be allowed to return to `To do`.

The API will use PostgreSQL for persistence. The first increment will not include a graphical user interface.

## Technology stack

- Java 25
- Spring Boot 4.1.2
- Apache Maven 3.10.0, using the Maven Wrapper
- PostgreSQL 18.7

## Documentation

Setup and run instructions will be added after they have been verified.