# Request Management API

A backend API for managing business requests, built with Spring Boot and PostgreSQL.

## Current functionality

- `GET /requests` returns the list of requests stored in PostgreSQL.
- `POST /requests` creates a request in PostgreSQL and returns it as JSON with `201 Created`.
- `PUT /requests/{id}` updates an existing request in PostgreSQL and returns `204 No Content`.

Requests currently have an ID, title, status, and description.

### Create a request

Set `API_BASE_URL` to your API's base URL, then send a JSON body to `POST /requests`.

```bash
curl -i "${API_BASE_URL}/requests" \
  -H 'Content-Type: application/json' \
  --data '{"title":"Review purchase order","description":"Check the quantities before approval."}'
```

The request body requires a non-empty `title` and accepts an optional `description`. A missing, null, or empty `title` returns `400 Bad Request`. The API generates the `id` and initializes the `status` to `TODO`.

A successful call returns `201 Created` with the saved request, including the submitted description when provided.

```json
{
  "id": 1,
  "title": "Review purchase order",
  "status": "TODO",
  "description": "Check the quantities before approval."
}
```

### Update a request

Send the new `title`, `status`, and `description` to `PUT /requests/{id}`. Use the ID of an existing request.

```bash
curl -i -X PUT "${API_BASE_URL}/requests/1" \
  -H 'Content-Type: application/json' \
  --data '{"title":"Review purchase order","status":"DONE","description":"Quantities verified."}'
```

A successful update returns `204 No Content` with an empty body. Supply a non-empty `title` and one of `TODO`, `IN_PROGRESS`, or `DONE` for `status`. Omitting `description` or setting it to `null` clears the stored description.

| Response | Condition |
| --- | --- |
| `400 Bad Request` | The title is missing, null, or empty. |
| `404 Not Found` | No request exists with the given ID. |
| `409 Conflict` | The update attempts to change the status from `DONE` to `TODO`. |

## Planned functionality

- Retrieve a request by its ID.
- Add creation and update timestamps to requests.

The first increment will not include a graphical user interface.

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
