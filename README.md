# Personal Life Tracking System

PLTS is an independently deployable LifeTrack service for recording daily life information and viewing personal history. V1 owns day entries, mood selections, journals, life pillars, manual pillar metrics, and reports built from execution activity supplied by EMS.

## LifeTrack boundaries

| System | Owns | PLTS relationship |
| --- | --- | --- |
| GMS | Goals, goal definitions, and goal progress | No V1 integration |
| EMS | Execution actions, status, completion time, optional score, and pillar attribution | PLTS accepts an action update and aggregates the supplied score and pillar |
| PLTS | Daily records, mood, journals, user pillars, manual measurements, and reporting | Independent database and API |

PLTS never writes to another service's database and does not copy the EMS action model. An action score is optional and belongs to EMS. PLTS counts eligible completed actions and sums only scores EMS supplied. An unscored completion counts as activity and adds no numeric score. Pillar attribution comes from EMS; PLTS does not classify an action or create a score for it.

## V1 capabilities

- One lazily created day entry per user and local calendar date, with an optional primary mood and short summary.
- Daily, weekly, and monthly completed-action totals, supplied score sums, and pillar groupings.
- Multiple DAILY journals per day and GENERAL journals without a day association. Journal content is structured TipTap JSON stored as PostgreSQL JSONB.
- User-managed pillars; the illustrative nine names in the handoff are not seeded as final product choices.
- Generic INTEGER or DECIMAL metrics under a pillar, with manually entered historical values, latest value, and paginated history.
- JWT ownership checks, optimistic versions on mutable records, and idempotent upserts of EMS action contributions.

## Run locally

Copy `.env.example` to `.env`, then start the app and PostgreSQL:

```powershell
Copy-Item .env.example .env
docker compose up --build
```

The API listens on port `8080`. Swagger UI is at [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html), and health is at [http://localhost:8080/actuator/health](http://localhost:8080/actuator/health).

For a Maven launch against Compose PostgreSQL:

```powershell
docker compose up -d postgres
./mvnw.cmd spring-boot:run
```

Local Compose uses the explicit `local` profile and example credentials. Production uses the `prod` profile, PostgreSQL, deployment-managed secrets, `OAUTH2_ISSUER_URI`, and at least one `OAUTH2_AUDIENCES` value. Configure the browser origin in `CORS_ALLOWED_ORIGINS`.

## API map

Business routes are under `/api/v1`; normal REST responses are returned without a success envelope.

| Area | Routes |
| --- | --- |
| Time zone | `GET`, `PUT /preferences/time-zone` |
| Days and moods | `PUT /days`, `GET /days/{date}`, `GET /days?from=&to=`, `GET /moods`, `GET /days/{date}/action-contributions` |
| Journals | `POST /journals`, `GET /journals`, `GET /journals/{id}`, `PUT /journals/{id}`, `DELETE /journals/{id}`; list by `type`, `date`, or `from`/`to` |
| Pillars | `POST`, `GET /pillars`, `PUT /pillars/{pillarId}` |
| Pillar activity | `GET /pillars/{pillarId}/activity-summary?from=&to=&granularity=` |
| Metric definitions | `POST`, `GET /pillars/{pillarId}/metrics`, `PUT /metrics/{metricId}`; set `active=false` to disable |
| Metric values | `POST`, `GET /metrics/{metricId}/entries`, `GET /metrics/{metricId}/latest`, `PUT`, `DELETE /metric-entries/{entryId}` |
| Performance | `GET /performance?from=&to=&granularity=DAILY\|WEEKLY\|MONTHLY` |
| EMS integration | `POST /integrations/ems/action-events` |

Lists use `page` and `size`; size is limited to 100. Journal and metric history are paginated. Updates to existing days, journals, pillars, metrics, and metric entries must send the current `version`.

## EMS integration contract

`POST /api/v1/integrations/ems/action-events` requires the JWT authority `SCOPE_plts.ems.write`. Its normalized request contains `actionId`, `userId`, `status`, optional `completedAt`, optional `score`, optional `pillarCode`, and recommended `eventId`, `sourceVersion`, and `sourceUpdatedAt`. The endpoint records one current contribution per stable EMS action ID. A source version at or below the stored version is ignored, so duplicate and out-of-order updates do not double count. `COMPLETED` is the eligible status; `IN_PROGRESS`, `PARTIALLY_COMPLETED`, `AVOIDED`, and the explicit integration tombstone status `DELETED` remove that action from completed totals.

Before the first completed action is accepted for a user, the user must set an IANA time zone with `PUT /api/v1/preferences/time-zone`. PLTS uses that time zone to derive the day from the EMS completion timestamp. No server-local timezone or implicit UTC fallback is used. Missing pillar codes remain unclassified; they are included in overall counts and appear with a null `pillarCode` in performance summaries, but do not appear under an owned pillar.

The current EMS repository is not yet a usable source for this integration. Its `ActionEntry` entity has a status and `loggedAt`, but no score or pillar field. Its DTO/migration also disagree with the entity: the DTO refers to `occurredAt`, the entity exposes `loggedAt` and `actionEntryDate`, and the migration defines `occurred_at` without the entity's status/date fields. There is no event contract in that repository. An EMS adapter or contract update must resolve these differences and supply score/pillar snapshots before live activity can flow to PLTS. PLTS does not infer either field. See [the implementation map](docs/PLTS_V1_IMPLEMENTATION.md).

## Data and score behavior

- Daily score totals are sums of non-null EMS scores. The total is `null` when no completed action in that period has a score; action count is still zero or positive independently.
- A completed action is counted once by EMS source action ID. A later completion correction moves its contribution to the new local date; a non-completed status or `DELETED` removes it from active reporting while retaining the latest source reference.
- Each contribution stores the observed score and pillar code as a PLTS-side snapshot. There are no cross-database foreign keys.
- Manual metric entries never affect action counts or scores. Metric definitions are not specialized health, fitness, or finance apps and do not calculate derived values.
- Journal updates accept a structured TipTap document (`content_format=tiptap-json-v1`) with a bounded node/mark set and safe link schemes. The API stores no generated HTML.

## Project structure

Domain controllers and DTOs follow the base service conventions under `controller`, `dto`, `entity`, `repository`, and `service.impl`. Shared JWT, auditing, request ID, error, OpenAPI, PostgreSQL, Flyway, and container infrastructure remain from the base. The original handoff is kept in [`docs/reference/PLTS_V1_System_Specification_and_Codex_Handoff.docx`](docs/reference/PLTS_V1_System_Specification_and_Codex_Handoff.docx).

## Current implementation gaps

- The EMS repository currently has no score or pillar properties and no published action event/API contract. PLTS's secured receiver is ready for a contract adapter, but direct ingestion is not connected.
- The final names and descriptions for the user's pillars remain a product decision, so PLTS does not seed nine speculative pillars.
- The existing Angular workspace has TipTap dependencies but no journal editor surface. The backend accepts the structured format; UI authoring and rendering still need integration work.
- The integration contract snapshots the latest source update per action. Long-term source event history and replay storage depend on the platform's eventual delivery mechanism.

## Build and checks

Use Java 25 and the Maven wrapper. Run `./mvnw --batch-mode verify` (PowerShell: `./mvnw.cmd --batch-mode verify`). CI runs the same lifecycle and builds the PLTS image. PostgreSQL remains the deployment database; Compose is local development only.
