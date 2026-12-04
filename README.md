## Assumptions / Notes

* Requests are never physically deleted from the database; deletion only changes their state to `DELETED`.
* Request name and body do not have to be unique.
* Lost updates are prevented for `PATCH` requests; the API consumer is responsible for sending the current version number.
* Optimistic locking is used.
* Revoked tokens are stored in the database, which is currently an in-memory H2 instance. As a result, the following sequence is possible using the IntelliJ `.http` file: login -> logout -> restart the application -> create a request. The revoked token is accepted again because it is still validly signed and not expired. With a durable database, revoked tokens would persist across restarts.
* There is no page size limit for pagination.
* In addition to the Java tests, an `.http` file is provided for convenient testing in IntelliJ. It can be run as a whole or request by request (similarly to Postman).
* In production, `app.jwt.secret` should be changed and preferably provided via an environment variable.
* Security has been added: registration, login and logout using JWT.
* Claude Code (Opus 5-5) was used during the implementation.