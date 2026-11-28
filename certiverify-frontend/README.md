# CertiVerify Global Frontend
React + Vite frontend for your Spring Boot microservices.

## Run
1. Extract ZIP and open folder in VS Code.
2. Run `npm install`
3. Copy `.env.example` to `.env`
4. Start backend services and Gateway (8080).
5. Run `npm run dev` and open the Vite URL.

Gateway endpoints expected:
- POST /auth/login, POST /auth/register
- GET/POST/DELETE /applications
- GET/POST/DELETE /certificates
- GET/POST/DELETE /verifications

Certificate create fields: applicationId, userId, courseName, certificateNumber, certificateHash, digitalSignature, qrCode.
Verification fields: certificateId (string), certificateHash, verifiedBy, status.
If backend DTOs differ, adjust `src/services/api.js` and form fields.
Configure Spring CORS to allow http://localhost:5173 if needed.
JWT is stored in sessionStorage and attached as Bearer; token creation alone does not secure backend endpoints.
