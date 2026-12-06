# Limitations and Risks

## Current limitations

- Data is held only in memory and resets when the process exits.
- One course offering and one fixed prerequisite are supported.
- There is no database, UI, authentication, catalog, or external identity integration.
- The CLI currently initializes a small fixed learner registry.
- Eligibility changes are exposed through `addLearner` replacement for testing; this is not a production learner-record API.

## Risks

- A process restart loses all state.
- Locking is process-local and would not prevent conflicts across multiple application instances.
- The fixed assumptions would need revision if the assessment expects configurable offerings or prerequisites.
- CLI input is intentionally minimal and does not form an external API contract.

## Follow-up options

- Add a repository abstraction and persistent database if the starter later requires it.
- Add HTTP or another application API boundary.
- Add optimistic or distributed locking for multiple service instances.

