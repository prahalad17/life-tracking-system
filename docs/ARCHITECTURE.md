# PLTS architecture

PLTS is one independently deployable Spring Boot service with its own PostgreSQL database. Its V1 domain modules are daily records and mood, journals, life pillars, manually tracked pillar metrics, and execution reporting. These are modules within PLTS, not separate services.

## Ownership boundaries

- PLTS owns `DayEntry`, `Mood`, `JournalEntry`, `LifePillar`, metric definitions and entries, user time-zone preferences, and the contribution snapshots used for reporting.
- EMS owns execution actions, their status and completion, optional action scores, and action-to-pillar attribution. PLTS stores only the source references and the minimum snapshot needed for idempotent aggregate reporting.
- GMS owns goals and goal progress. PLTS V1 has no GMS integration.
- Services never share databases or create cross-service foreign keys.

## Request paths

User request: request ID filter → stateless JWT resource server → versioned controller → service transaction and ownership check → PLTS repository → PostgreSQL.

EMS activity update: service-authorized integration endpoint → validate the normalized EMS payload and source version → resolve the user's configured time zone → upsert the action contribution → create/find the local DayEntry → derive reporting from stored contributions.

Controllers validate and map HTTP input. Services enforce business rules, user ownership, transaction boundaries, and idempotency. Repositories persist PLTS-owned records. DTOs are returned instead of JPA entities.

## Aggregate semantics

Only `COMPLETED` EMS action updates are eligible for V1 completed-activity reports. Each stable EMS action ID has one current contribution. Completed action count includes unscored actions. Score totals sum only non-null scores supplied by EMS; no normalization, default score, or action weighting is performed. A missing pillar stays unclassified. The supplied pillar code is stored as a snapshot and is never inferred by PLTS.

Day records are lazy and unique by `(user_id, entry_date)`. Journals are one table: `DAILY` entries require an owned day; `GENERAL` entries have no day. Metrics are independent manual records under a user's PLTS pillar and never change execution totals.

## Integration boundary

`POST /api/v1/integrations/ems/action-events` is a small REST receiver, protected by `SCOPE_plts.ems.write`. It is an explicit PLTS-side contract, not a claim that the present EMS implementation can already call it. The current EMS entity contains no action score or pillar and the source DTO, entity, and migration disagree on completion-time/status fields. Resolve the source contract before connecting a producer. Do not add a broker or copy EMS domain logic into PLTS to hide that gap.

The user configures a valid IANA time zone at `/api/v1/preferences/time-zone`; PLTS converts `completedAt` to a local date. The receiver uses `sourceVersion` when present to ignore old or repeated deliveries. The current contribution is retained for corrections/reversals; an event ledger or replay mechanism is deferred until EMS delivery standards are agreed.
