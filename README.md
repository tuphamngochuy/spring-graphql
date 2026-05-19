# graphql

Spring Boot 4 GraphQL service with OTP-based authentication, JWT tokens, PostgreSQL, Redis, and a Docker/ECS deployment path.

## Stack

- Java 21, Spring Boot 4.0
- Spring for GraphQL (HTTP at `/graphql`, GraphiQL at `/graphiql`)
- Spring Data JPA + PostgreSQL (Liquibase migrations)
- Spring Data Redis (OTP/refresh-token storage)
- JJWT for access / refresh / OTP tokens

## Layout

```
src/main/java/com/huy/graphql/
  common/        cross-cutting (security, validation, errors, base entities, graphql interceptors)
  id/            identity domain (User, UserAlias, sign-up / sign-in / me)
src/main/resources/
  graphql/       SDL split per domain (schema, common, auth, user)
  db/changelog/  Liquibase master + per-change YAML files
infra/cfn/       CloudFormation (network)
deploy/          ECS task definition, SSM bootstrap
.github/workflows/deploy.yml   build, push to ECR, deploy to ECS
```

## Prerequisites

- JDK 21
- Docker (for Postgres / Redis / RabbitMQ via `compose.yaml`)
- `make` (optional, all targets are thin wrappers around `./mvnw`)

## Local development

```bash
make infra-up        # postgres:5437, redis:6382, rabbitmq:5672/15672
cp .env.example .env # set DB_HOST, DB_PORT, DB_NAME, DB_USER, DB_PASSWORD, JWT_SECRET, REDIS_*
make migrate         # liquibase update
make start           # spring-boot:run -> http://localhost:8080/graphiql
```

Other Make targets:

| Target | Purpose |
|---|---|
| `make build` | `mvn -DskipTests package` |
| `make test` | `mvn test` |
| `make migration-create name=<slug>` | scaffold a new changelog under `src/main/resources/db/changelog/changes/` |
| `make seed-run` / `seed-create` | run / scaffold seed changelogs |
| `make docker-build` | build `linux/arm64` image |
| `make docker-push` | build + push to ECR (`:$IMAGE_TAG` and `:latest`) |

## GraphQL API

All schema files live under `src/main/resources/graphql/` and are loaded together.

### Auth flow

1. `mutation signUp(input)` / `signIn(input)` → returns `OtpTokenPair` (`otpToken`, `refreshOtpToken`).
2. `mutation confirmSignUp(input)` / `confirmSignIn(input)` → returns `AuthTokenPair` (`accessToken`, `refreshToken`).
3. Subsequent requests send the JWT in the **`X-Authorization`** header (the `Bearer ` prefix is accepted and stripped).
4. `query me` returns the authenticated `User`.

OTP tokens for the confirm step also travel via `X-Authorization` (see `OtpHeaderInterceptor`).

## Configuration

Environment variables (all have sensible defaults except `JWT_SECRET` and DB settings):

| Var | Default |
|---|---|
| `SERVER_PORT` | `8080` |
| `DB_HOST` / `DB_PORT` / `DB_NAME` / `DB_USER` / `DB_PASSWORD` | — (required) |
| `REDIS_HOST` / `REDIS_PORT` / `REDIS_PASSWORD` | `localhost` / `6379` / `""` |
| `JWT_SECRET` | dev-only fallback (override in non-dev) |
| `OTP_TTL` / `REFRESH_OTP_TTL` / `ACCESS_TTL` / `REFRESH_TTL` | `5m` / `30m` / `15m` / `30d` |
| `LIQUIBASE_CONTEXTS` | `prod` |
| `GRAPHIQL_ENABLED` | `true` |

## Deployment (AWS)

- Image: multi-stage `Dockerfile`, built `linux/arm64`, pushed to ECR via `make docker-push`.
- Compute: ECS Fargate task defined in `deploy/ecs-task-definition.json`.
- Secrets/config: bootstrapped via `deploy/ssm-bootstrap.sh` (SSM Parameter Store).
- CI/CD: `.github/workflows/deploy.yml` builds, pushes, and updates the ECS service on push.
- Health: actuator probes at `/actuator/health/liveness` and `/actuator/health/readiness`.
