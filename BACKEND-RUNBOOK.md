# Backend runbook

## Local prerequisites

- Java 25 and Maven on `PATH` (or `JAVA_HOME` set to Java 25).
- PostgreSQL running with the existing `auth_db`, `application_db`,
  `certificate_db`, and `verification_db` databases.
- A local `.env` copied from `.env.example` with the existing database password
  and a Base64-encoded JWT secret of at least 256 bits.
- Docker Desktop for the container checks.

Do not commit `.env`, rotate credentials if they were exposed, and do not run
`docker compose down -v`.

## Run focused Maven tests

From the project directory:

```powershell
.\run-backend-tests.ps1
```

The runner executes `mvn -B test` once in each service and writes
`backend-test-report.csv`. It returns exit code 1 if any service fails.

## Build and start the deployment

```powershell
.\build-backend.ps1
docker compose --env-file .env build
docker compose --env-file .env up -d
```

Wait for Eureka and the services to register, then check:

```powershell
Invoke-WebRequest http://localhost:8761/actuator/health
Invoke-WebRequest http://localhost:8080/actuator/health
```

The application, certificate, verification, and auth APIs are accessed through
the Gateway on port 8080. Direct service ports are useful for diagnostics only.
Use a registered account to obtain a token from `POST /auth/login`, then send
`Authorization: Bearer <token>` to protected endpoints.

## Central Swagger UI

Open the single Gateway documentation page:

```text
http://localhost:8080/swagger-ui.html
```

The service selector contains Auth, Application, Certificate, Verification,
and Gateway documentation. Click **Authorize** and enter `Bearer <token>` from
`POST /auth/login`. The service OpenAPI documents use the Gateway URL as their
server, so **Try it out** calls port 8080 rather than downstream ports.

The raw documents are available through the Gateway at:

```text
/auth/v3/api-docs
/applications/v3/api-docs
/certificates/v3/api-docs
/verifications/v3/api-docs
/v3/api-docs
```

These documentation paths are public; business endpoints remain protected by
the existing JWT security rules.

## Safe cleanup

```powershell
docker compose stop
docker compose rm -f
```

Do not remove volumes or databases.
