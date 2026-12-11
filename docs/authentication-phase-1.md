# AIKYA User Service — Phase 1 Authentication

## Scope

Phase 1 provides customer registration, email/password authentication, signed JWT access tokens, and role-based API authorization.

## Configuration

Set `JWT_SECRET` before starting the service. It must be a Base64-encoded value containing at least 32 cryptographically random bytes (256 bits). Do not commit the secret.

Git Bash:

```bash
export JWT_SECRET="$(openssl rand -base64 32)"
./mvnw spring-boot:run
```

PowerShell:

```powershell
$env:JWT_SECRET = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
./mvnw spring-boot:run
```

The access-token lifetime is 900 seconds (15 minutes). The issuer is `aikya-user-service`. Tokens are signed with HS256. This shared-secret setup is suitable for the current single-service learning environment; a multi-service production deployment should evaluate asymmetric signing and managed key rotation.

## Register a customer

`POST /api/v1/auth/register`

```json
{
  "email": "customer@example.com",
  "password": "StrongPassword123!"
}
```

Password policy: 12–72 characters, including uppercase, lowercase, a number, and a special character; BCrypt also enforces a maximum of 72 UTF-8 bytes. Email is trimmed and normalized to lowercase. New users receive the `CUSTOMER` role. The response does not include the password hash.

Expected success status: `201 Created`.

## Login

`POST /api/v1/auth/login`

```json
{
  "email": "customer@example.com",
  "password": "StrongPassword123!"
}
```

Expected success response contains `accessToken`, `tokenType` (`Bearer`), and `expiresIn` (seconds). Invalid credentials return a generic `401 Unauthorized` response.

## Verify the token

`GET /api/v1/access/me`

Header:

```
Authorization: Bearer <accessToken>
```

This protected endpoint returns the authenticated user ID, email, and roles from the validated token.

## Authorization rules

- `POST /api/v1/auth/register` and `POST /api/v1/auth/login` are public.
- `GET /actuator/health` is public.
- `/api/v1/admin/**` requires `ROLE_ADMIN`.
- `/api/v1/customer/**` requires `ROLE_CUSTOMER`.
- Other endpoints require authentication.
- Missing/invalid authentication returns 401; authenticated users without the required role receive 403.

## Database prerequisite

The `roles` table must contain `CUSTOMER` and `ADMIN`. The initial Flyway migration seeds these role rows for a fresh database. Existing databases that were baselined at version 1 should be checked:

```sql
SELECT id, name FROM roles;
```

## Current boundaries

Refresh tokens, logout/revocation, OTP/email verification, login throttling, and account lockout policy are intentionally outside this Phase 1 implementation and belong to later modules.
