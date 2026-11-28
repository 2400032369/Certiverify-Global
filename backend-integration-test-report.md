# Backend integration test report

Generated: 2026-10-29 23.46.20 +05:30

| Metric | Count |
|---|---:|
| PASS | 33 |
| FAIL | 3 |
| NOT VERIFIED | 0 |

| Test | Expected | Actual | Status | Details |
|---|---|---|---|---|
| eureka-server health | 200 | 200 | PASS | JSON response received |
| api-gateway health | 200 | 200 | PASS | JSON response received |
| auth-service health | 200 | 403 | FAIL |  |
| application-service health | 200 | 200 | PASS | JSON response received |
| certificate-service health | 200 | 200 | PASS | JSON response received |
| verification-service health | 200 | 200 | PASS | JSON response received |
| Unauthenticated applications rejected | 401/403 | 401 | PASS |  |
| Unauthenticated certificates rejected | 401/403 | 401 | PASS |  |
| Unauthenticated verifications rejected | 401/403 | 401 | PASS |  |
| Malformed JWT rejected | 401/403 | 401 | PASS |  |
| Invalid JWT signature rejected | 401/403 | 401 | PASS |  |
| Register integration user | 201 | 201 | PASS | JSON response received |
| Login with registered user | 200 | 200 | PASS | message response received |
| Login response contains JWT | 200 | 200 | PASS | token field present; token value suppressed |
| Authenticated Gateway applications request | 200 | 200 | PASS | JSON response received |
| Create application | 201 | 201 | PASS | JSON response received |
| Read application | 200 | 200 | PASS | JSON response received |
| Update application | 200 | 200 | PASS | JSON response received |
| Create certificate | 201 | 201 | PASS | JSON response received |
| Read certificate | 200 | 200 | PASS | JSON response received |
| Update certificate | 200 | 405 | FAIL | error response received |
| Missing certificate returns 404 | 404 | 500 | FAIL | error response received |
| Create matching verification | 201 | 201 | PASS | JSON response received |
| Read matching verification | 200 | 200 | PASS | JSON response received |
| Update matching verification | 200 | 200 | PASS | JSON response received |
| Matching certificate hash is VALID | 201 | 201 | PASS | status VALID; certificate lookup and hash comparison completed through Docker service configuration |
| Create mismatching verification | 201 | 201 | PASS | JSON response received |
| Mismatching certificate hash is INVALID | 201 | 201 | PASS | verification status INVALID |
| List applications | 200 | 200 | PASS | error response received |
| List certificates | 200 | 200 | PASS | error response received |
| List verifications | 200 | 200 | PASS | error response received |
| Verification Service reachable through Gateway | 200 | 200 | PASS | verification list request completed through the discovered route |
| Delete verification (cleanup) 14 | 204 | 204 | PASS |  |
| Delete verification (cleanup) 15 | 204 | 204 | PASS |  |
| Delete certificate (cleanup) 13 | 204 | 204 | PASS |  |
| Delete application (cleanup) 9 | 204 | 204 | PASS |  |
