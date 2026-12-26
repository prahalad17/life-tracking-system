# PLTS V1 implementation map

This repository adapts the LifeTrack Spring Boot base to the PLTS V1 business definition. The full source handoff is preserved at `docs/reference/PLTS_V1_System_Specification_and_Codex_Handoff.docx`.

## Capability mapping

| Handoff area | Implementation |
| --- | --- |
| Daily record and mood | `day_entry`, `mood`, `DayEntryService`, `DayEntryController`; unique owner/date constraint and seeded selectable moods |
| Daily execution aggregate | `ems_action_contribution`; current source action state is counted only while `eligible=true`; score total is the sum of supplied non-null action scores |
| Journals | One `journal_entry` table; DAILY links to an owned day; GENERAL has no day; JSON document validation and JSONB persistence |
| Life pillars | User-owned `life_pillar` rows with codes, display fields, ordering, and active state; no speculative default pillar list |
| Pillar metrics | Generic INTEGER/DECIMAL definitions plus appendable historical numeric entries; value history is independent of execution reporting |
| Reports | Day, performance, and pillar activity endpoints support daily, weekly, and monthly grouping with count and score totals |
| User ownership | User-facing operations resolve the owner from JWT `sub` and scope record access by UUID owner ID |
| Time handling | User chooses an IANA time zone via `/api/v1/preferences/time-zone`; EMS `completedAt` is converted to that local date |

The database migration is `src/main/resources/db/migration/V1__create_plts_domain.sql`. It adds only PLTS tables and PLTS-local foreign keys. There are no GMS or EMS database references.

## Implemented rules

- One day entry exists at most for each `(user_id, entry_date)`. It is created only when a user writes day information or an eligible EMS action arrives.
- Only status `COMPLETED` contributes to completed-action reporting. A completed action with a null score still increments counts. Score totals remain null when the period contains no scored action.
- A stable `(source_system, source_action_id)` key prevents duplicate action rows. A higher `sourceVersion` replaces the previous contribution; an equal or lower version is ignored. Updates to a non-completed state or the explicit `DELETED` integration tombstone stop the contribution from being counted.
- Supplied pillar codes are stored on contribution rows. Missing codes are unclassified. PLTS does not infer a code or look up a pillar in EMS.
- Daily and GENERAL journals use one model. A DAILY entry requires a date and a DayEntry; GENERAL must omit the date. Supported TipTap nodes and marks are bounded, link targets are restricted to HTTP, HTTPS, and mailto, and generated HTML is not stored.
- Metric values are validated against the owning definition's INTEGER or DECIMAL type. Metric entries never contribute to daily score. Deletion marks an entry inactive so its audit metadata remains available; inactive values do not appear in history or latest-value results.
- Mutable records require their current `version` on update. Owner mismatch is reported as not found.

## EMS contract gap

The PLTS receiver is a documented REST contract, not a connected EMS producer. It requires the action ID, user UUID, execution status, actual completion timestamp for completed actions, optional EMS-assigned score and pillar code, and ideally event ID/source version/update timestamp. It accepts only the fields needed for PLTS reporting and does not model an EMS action.

Inspection of the sibling `execution-management-service` repository found these issues in the current source:

- `ActionEntry` exposes `actionEntryStatus` and `loggedAt`; it contains no `score` or pillar association.
- `ActionEntryResponse` and `ActionEntryCreateRequest` refer to `occurredAt`, while the entity source exposes `loggedAt` and `actionEntryDate`.
- The EMS migration creates `occurred_at` and does not define the entity's `action_entry_status` or `action_entry_date` columns.
- No event or REST integration contract is present in EMS.

Do not connect an EMS producer until those source/schema/DTO differences and the optional score/pillar fields are resolved in the EMS contract. A producer can then map its actual action record into `EmsActionEventRequest`. No broker or polling job was added because the workspace does not establish one.

The integration endpoint requires `SCOPE_plts.ems.write`. Identity-provider configuration must assign that scope only to the trusted EMS adapter. User-facing APIs continue to derive user ownership from the caller's own JWT subject.

## Decisions kept open

- The final names and descriptions for the nine intended pillars remain unconfirmed. Users can create their own PLTS pillars; EMS codes must be aligned explicitly before reporting them under a pillar.
- The current EMS repository does not identify an event delivery mechanism or source version convention. The PLTS row is an idempotent current-state contribution, not a durable event ledger or replay store.
- The UI includes TipTap dependencies, but no journal editing surface exists yet. The API uses `tiptap-json-v1` to align with the available editor family; UI authoring, rendering, and editor-schema parity still need to be connected.
- The receiver preserves the latest score/pillar snapshot delivered for the action. The producer must send the pillar attribution snapshot associated with completion rather than re-resolving a current pillar mapping. If the product requires immutable attribution plus later correction history, the EMS event/version semantics and PLTS history retention need an explicit contract.
- The receiver treats `COMPLETED` as the reportable completed status, consistent with the EMS enum source. The producer must send a later non-completed status or `DELETED` tombstone when a contribution is reversed.

## API groups

- `/api/v1/days`, `/api/v1/moods`, `/api/v1/preferences/time-zone`
- `/api/v1/journals`
- `/api/v1/pillars` and `/api/v1/pillars/{id}/activity-summary`
- `/api/v1/pillars/{id}/metrics`, `/api/v1/metrics/{id}/entries`, `/api/v1/metrics/{id}/latest`, `/api/v1/metric-entries/{id}`
- `/api/v1/performance`
- `/api/v1/integrations/ems/action-events`

All application routes use the existing REST error schema, request ID, JWT, CORS, and PostgreSQL/Flyway infrastructure. Paginated routes cap page size at 100.

## Follow-up for full LifeTrack integration

1. Reconcile EMS ActionEntry entity, request/response DTOs, and database migration.
2. Add/confirm the authoritative optional action score and stable pillar code on EMS records.
3. Define the EMS-to-PLTS delivery shape for completion, correction, reversal, deletion, event identity, ordering, retry, and service scope.
4. Connect the trusted EMS adapter and provision `plts.ems.write` to its service identity.
5. Confirm product pillar codes and align them between EMS and PLTS.
6. Connect the TipTap editor UI to journal CRUD and verify supported JSON schema/rendering.
