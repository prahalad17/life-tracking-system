# PLTS technical decisions

- Java 25 and Spring Boot 4.2.1 are retained from the repository baseline; CI and the container use Java 25.
- PostgreSQL is PLTS's only service database. Flyway owns schema changes; Hibernate validates the deployed schema.
- API success bodies use conventional REST representations. Errors use the existing Problem Details shape with request IDs.
- JWT `sub` is the owner identity and uses the LifeTrack UUID convention. User-facing operations do not accept a caller-selected owner ID.
- PLTS stores each completed EMS action's optional score and pillar code as a source snapshot. It does not assign action scores, normalize totals, or infer pillar codes.
- A null score is valid and does not change completed-action count. A daily/period score total is null when no action supplied a score.
- The user's IANA time zone determines a completed action's DayEntry date. No server-local timezone is used.
- Journals use one DAILY/GENERAL model and a structured TipTap JSON document. The UI must use a compatible schema and safely render the document.
- Metric entries are independent manual history records; they do not change execution reporting.
- No API gateway, broker, service registry, distributed configuration service, or tracing backend is introduced for PLTS V1.

## Open integration decisions

- EMS currently lacks action score and pillar fields and has a source/entity/migration mismatch. Resolve the producer contract before enabling an EMS adapter.
- Define the EMS delivery/version/retry/replay convention before adding durable event history.
- Confirm the user's final pillar names and stable codes across EMS and PLTS.
- Connect the existing TipTap dependency to a journal UI and verify editor schema parity.
