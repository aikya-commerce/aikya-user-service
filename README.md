# aikya-user-service

AIKYA identity service responsible for user registration, authentication, token lifecycle and role-based authorization.

## Technology baseline

- Java 21
- Spring Boot 4.2.0
- Spring MVC and Spring Security
- Spring Security OAuth2 Resource Server support for JWT
- Spring Data JPA with PostgreSQL
- Spring Data Redis for refresh-token/session lifecycle
- Spring Cloud Netflix Eureka client
- Actuator health endpoints

## Local dependencies

- PostgreSQL database: `aikya_users`
- Redis: `localhost:6379`
- Eureka Server: `localhost:8761`

Configuration is environment-variable based. Defaults in `application.yml` are for local development only. The schema is configured with Hibernate `ddl-auto=validate`; create and version database schema through migrations before starting the service.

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

Passwords will be stored using BCrypt. Access tokens will be short-lived JWTs. Refresh tokens will be opaque, high-entropy values and stored only as hashes in Redis, with rotation on refresh. PostgreSQL remains the source of truth for users and roles; Redis stores session and refresh-token lifecycle state.

The API Gateway will validate JWT signatures and claims for routed requests. Each business service must still enforce its own authorization boundary; gateway checks alone are not sufficient.

## Configuration

Supported environment variables:

- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD`
- `SERVER_PORT`
- `EUREKA_DEFAULT_ZONE`

Do not commit real credentials, signing keys, or production secrets.
