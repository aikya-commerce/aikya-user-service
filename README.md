# aikya-user-service

AIKYA identity service responsible for user registration, authentication, token lifecycle and role-based authorization.

## Technology baseline

- Java 21
- Spring Boot 4.2.0
- Spring MVC and Spring Security
- Spring Security OAuth2 Resource Server support for JWT
- Spring Data JPA with MySQL
- Spring Data Redis for refresh-token/session lifecycle
- Spring Cloud Netflix Eureka client
- Actuator health endpoints

## Local dependencies

- MySQL database: `aikya_users`
- Redis: `localhost:6379`
- Eureka Server: `localhost:8761`

Configuration is environment-variable based. Defaults in `application.yml` are for local development only. Flyway manages schema changes from `src/main/resources/db/migration`; Hibernate uses `ddl-auto=validate` and does not create or update tables.

### Database migrations

- Migration scripts use Flyway's versioned naming convention, for example `V1__create_user_tables.sql`.
- A fresh empty `aikya_users` database runs V1 automatically at startup.
- The current local `aikya_users` database already contains the initial tables created manually. Flyway is configured with baseline version 1 so it records that existing schema as the V1 baseline instead of replaying V1 over existing tables.
- This baseline setting is intended for this known local database. For a new environment, provision an empty service-owned database and let Flyway apply migrations. Do not baseline an unrelated or partially populated schema.
- Keep Hibernate `ddl-auto=validate`; use new Flyway migrations for future schema changes.

## Planned API

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/auth/register` | Register a customer |
| POST | `/api/v1/auth/login` | Authenticate and issue tokens |
| POST | `/api/v1/auth/refresh` | Rotate refresh token |
| POST | `/api/v1/auth/logout` | Revoke session |
| GET | `/api/v1/users/me` | Return authenticated user's profile |
| GET | `/api/v1/admin/**` | Example ADMIN-only operations |

These endpoints are planned contracts; they are not implemented in the initial scaffold.

## Security design

Passwords will be stored using BCrypt. Access tokens will be short-lived JWTs. Refresh tokens will be opaque, high-entropy values and stored only as hashes in Redis, with rotation on refresh. MySQL remains the source of truth for users and roles; Redis stores session and refresh-token lifecycle state.

The API Gateway will validate JWT signatures and claims for routed requests. Each business service must still enforce its own authorization boundary; gateway checks alone are not sufficient.

## Configuration

Supported environment variables:

- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD`
- `SERVER_PORT`
- `EUREKA_DEFAULT_ZONE`

Do not commit real credentials, signing keys, or production secrets.
