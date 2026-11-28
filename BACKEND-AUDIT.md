# CertiVerify Global backend audit

Audit date: 2026-10-29

## Evidence status

`PASS` means supported by source inspection and/or an executed check. `FAIL` means
the inspected implementation does not meet the rubric. `NOT VERIFIED` means the
check requires a running environment or a command that was unavailable.

The initial Maven audit was attempted for all six services. It was blocked before
Maven started because the execution environment had neither `powershell.exe` nor
`cmd.exe`. Therefore no Maven test or build is reported as passed or failed.

## Rubric mapping

| Criterion | Requirement | Status | Evidence |
|---|---|---|---|
| 1 | Six service applications and ports exist | PASS (inspection) | Six `pom.xml` files, Spring Boot application classes, and ports 8761/8080/8081-8084 are present. |
| 1 | Eureka server/client wiring | PASS (inspection) | `eureka-server` enables Eureka Server; clients use the `eureka-server` Docker DNS name in `docker-compose.yml`. Runtime registration is NOT VERIFIED. |
| 1 | Container database and service URLs | PASS (inspection) | Compose uses `host.docker.internal` for PostgreSQL and service DNS for Eureka/certificate calls. Local configuration consistency was incomplete and is corrected by this review. |
| 1 | Health endpoints | PASS (inspection) | Actuator health/info exposure is configured. Runtime responses are NOT VERIFIED. |
| 1 | Build and startup of all services | NOT VERIFIED | Maven could not launch in the audit environment. |
| 2 | JWT generation/signature validation | PASS (inspection) | Auth uses JJWT HMAC signing and Gateway/Verification use HS256 resource-server decoders with the same Base64 format. Executed positive/negative checks are pending. |
| 2 | Missing, malformed, invalid, expired token handling | PASS (inspection) | Gateway and Verification require authentication; Auth rejects invalid filter tokens. Executed HTTP checks are NOT VERIFIED. |
| 2 | Secret management | PARTIAL | The existing `.env` contains local PostgreSQL/JWT values; it is now ignored by the root `.gitignore`, a placeholder `.env.example` is supplied, and source JWT fallbacks are removed. Rotate any value that has ever been shared outside the local machine. |
| 2 | Role-based authorization | NOT VERIFIED / GAP | A role claim is issued, but no endpoint policy uses `hasRole`/`@PreAuthorize`; the intended student/admin matrix is not documented. |
| 3 | Gateway routes and service discovery | PASS (inspection) | Application, certificate, verification, and auth routes use `lb://` service IDs. Runtime routing is NOT VERIFIED. |
| 3 | Application CRUD and missing-resource status | PASS (inspection) | CRUD endpoints exist; application service maps missing IDs to 404. |
| 3 | Certificate CRUD and missing-resource status | PASS (inspection) | Certificate create/read/update/delete endpoints now exist and missing IDs use 404 `ResponseStatusException`. Runtime status evidence is NOT VERIFIED. |
| 3 | Verification-to-certificate integration | PASS (inspection) | Verification calls the configured certificate URL and compares certificate hashes. Network failure produces an INVALID verification; runtime behavior is NOT VERIFIED. |
| 3 | Validation and exception handling | PARTIAL | Application/certificate request validation exists; verification and auth request bodies lacked equivalent validation and global error response coverage. |
| 4 | Automated tests beyond smoke context | PASS (source) / NOT VERIFIED (execution) | Focused JWT, certificate missing-resource, and verification hash tests are added. Maven execution remains blocked in this environment. |
| 4 | Repeatable Windows test runner/report | PASS (deliverable) | `run-backend-tests.ps1` is added; it records per-service Maven results and writes a report. |
| 4 | Docker end-to-end HTTP checks | NOT VERIFIED | Requires Docker, PostgreSQL, six containers, and valid local `.env` values. No destructive database or volume operation was run. |

## Highest-priority gaps

1. Remove production-looking JWT/database defaults from source configuration.
2. Make local and container configuration consistent through environment variables.
3. Add certificate update support and proper 404 responses.
4. Replace context-only confidence with focused unit tests for JWT, CRUD missing
   resources, validation, and verification hash matching.
5. Execute the supplied runner on a Windows machine with Java 25, Maven, Docker,
   and the existing PostgreSQL databases.

## Remaining gaps before frontend integration

- Runtime Maven/build/startup evidence and Eureka registration evidence.
- Docker health and end-to-end HTTP evidence.
- A confirmed business role matrix for admin/student write operations.
- Authentication/authorization tests against the deployed Gateway.
- Review and rotation of the local `.env` values outside source control.
