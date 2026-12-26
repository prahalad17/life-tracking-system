# PLTS service operation guide

This repository is now the PLTS V1 service, derived from the LifeTrack base microservice. It is not a blank service template. Keep business data in this service's PostgreSQL database and use the published HTTP boundary for all other LifeTrack systems.

## Local configuration

Copy `.env.example` to `.env` and run `docker compose up --build`. The local profile uses PostgreSQL from Compose. For a Maven-launched app, start the `postgres` service first and use `./mvnw.cmd spring-boot:run` on Windows or `./mvnw spring-boot:run` on Unix.

Set `OAUTH2_ISSUER_URI`, `OAUTH2_AUDIENCES`, optional `OAUTH2_JWK_SET_URI`, `KEYCLOAK_CLIENT_ID`, `CORS_ALLOWED_ORIGINS`, and PostgreSQL connection settings for deployment. Production must use `prod`; database passwords and identity-provider configuration belong in the deployment secret store. Flyway migrations are append-only after reaching shared environments.

## User identity and authorization

User-facing records take their owner from the validated JWT subject through `CurrentUserProvider`; the API does not accept a caller-selected owner ID. The LifeTrack services use UUID subjects. Every read/update/delete query is scoped by owner ID. Update DTOs carry the resource's current `version` to reject stale edits.

The EMS receiver requires the `plts.ems.write` scope. Map the EMS service credential to that scope at the identity provider before enabling a producer. Do not grant the scope to ordinary browser clients.

## Domain and persistence

Use `/api/v1`. Add PLTS domain behavior under the existing responsibility-based packages. Use a migration for every schema change, keep JPA associations lazy by default, add indexes for real queries, and return DTOs rather than entities. User-owned tables carry `user_id`; foreign keys stay within PLTS.

The source contribution table uses a stable EMS action reference for idempotency. Do not add action scoring, pillar classification, score caps, score normalization, or action-to-metric correlation in PLTS. If source status, timestamp, score, or pillar fields change, revise the integration DTO and document the producer contract.

## Further guidance

See [PLTS V1 implementation map](PLTS_V1_IMPLEMENTATION.md), [API standards](API_STANDARDS.md), [database standards](DATABASE_STANDARDS.md), [security](SECURITY.md), [configuration](CONFIGURATION.md), and [Docker/deployment](DOCKER_AND_DEPLOYMENT.md). The original product handoff is in `docs/reference/`.
