# Request Manager

Request Manager is a REST API (JSON, no GUI) for managing requests throughout their lifecycle. Each request has a name, a body and a state: `CREATED`, `VERIFIED`, `ACCEPTED`, `PUBLISHED`, `REJECTED` or `DELETED`. The API supports creating, editing, verifying, accepting, publishing, rejecting and deleting requests. A unique publication ID is assigned when a request is published. Every state change is recorded in an audit log, and requests can be browsed with pagination and filtered by name and state. All operations require authentication with a JWT token obtained after registration and login.

## Assumptions / Notes

* Requests are never physically deleted from the database; deletion only changes their state to `DELETED`.
* Request name and body do not have to be unique.
* Lost updates are prevented for `PATCH` requests; the API consumer is responsible for sending the current version number.
* Revoked tokens are stored in the database, which is currently an in-memory H2 instance. As a result, the following sequence is possible using the IntelliJ `.http` file: login -> logout -> restart the application -> create a request. The revoked token is accepted again because it is still validly signed and not expired. With a durable database, revoked tokens would persist across restarts.
* There is no page size limit for pagination.
* In addition to the Java tests, an `.http` file is provided for convenient testing in IntelliJ. It can be run as a whole or request by request (similarly to Postman).
* In production, `app.jwt.secret` should be changed and preferably provided via an environment variable.
* Security has been added: registration, login and logout using JWT.
* Claude Code (Opus 5-5) was used during the implementation.