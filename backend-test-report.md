# Backend test report

Run date: 2026-10-29

## Result

The repeatable runner is [run-backend-tests.ps1](./run-backend-tests.ps1). It
could not be executed in the audit environment because neither
`powershell.exe`/`pwsh.exe` nor `cmd.exe` was available. Maven was therefore
never launched.

| Service | Maven command | Result |
|---|---|---|
| eureka-server | `mvn -B test` | NOT VERIFIED — runner unavailable |
| auth-service | `mvn -B test` | NOT VERIFIED — runner unavailable |
| application-service | `mvn -B test` | NOT VERIFIED — runner unavailable |
| certificate-service | `mvn -B test` | NOT VERIFIED — runner unavailable |
| verification-service | `mvn -B test` | NOT VERIFIED — runner unavailable |
| api-gateway | `mvn -B test` | NOT VERIFIED — runner unavailable |

Focused tests added by this review:

- JWT generation, claims, tampering, and expiration:
  `auth-service/src/test/java/com/certiverify/auth/service/JwtServiceTest.java`
- Certificate missing-resource status:
  `certificate-service/src/test/java/com/certiverify/certificate/service/CertificateServiceTest.java`
- Verification hash match, missing certificate, and missing verification:
  `verification-service/src/test/java/com/certiverify/verification/service/VerificationServiceTest.java`

These are source deliverables, not claimed execution passes. On the intended
Windows development machine, run the PowerShell runner and retain the generated
`backend-test-report.csv` as the executable evidence.
