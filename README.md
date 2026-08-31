# Patient Observation Tracker

 A small clinical-record system based on Fowler's *Analysis Patterns* Observations & Measurements: clinical staff record **measurements** (numeric value + unit) and **category observations** (present/absent for a qualitative phenomenon) against patients, evaluate them with diagnostic rules, and keep a full command + audit trail.

## Intent covered

- **F1–F5** — patient CRUD/list; phenomenon-type catalogue (knowledge level: quantitative units vs qualitative phenomena); protocol catalogue with accuracy rating; recording measurements and category observations with both recording and applicability timestamps.
- **F6** — "Evaluate rules" runs active associative functions over a patient's active observations and returns inferred concepts; inferences are shown, never auto-saved.
- **F7–F8** — reverse-chronological observation list; reject with a reason, kept visible for audit but excluded from evaluation.
- The knowledge level (`PhenomenonType`, `Phenomenon`, `Protocol`, `AssociativeFunction`) is only ever edited by staff through the catalogue — never as a side effect of recording an observation.
- Four-layer separation is enforced: `controller/` (HTTP + DTOs only) → `manager/` (use-case orchestration, events) → `engine/` (replaceable algorithms) → `resource/` (JPA access). Engines do not call engines; ResourceAccess does not publish events.

## Design patterns

**Strategy** — `engine/DiagnosisEngine` evaluates rules through the `strategy/DiagnosisStrategy` interface (`evaluate(rule, observations)`), implemented by `SimpleConjunctiveStrategy`, which fires a rule only when all argument concepts are present. `AssociativeFunction` already carries `strategyType`/`threshold`, so a second strategy drops in without touching the engine's loop.

**Observer** — `manager/ObservationManager` publishes `ObservationSavedEvent` via Spring's `ApplicationEventPublisher` on every create/reject. `listener/AuditLogListener` appends to the audit log and `listener/RuleEvaluationListener` re-evaluates rules for the affected patient; neither is known to the save path, so further listeners are additive.

**Factory** — `factory/ObservationFactory` is the only place `Measurement` and `CategoryObservation` are constructed. Backed by `engine/ObservationValidationEngine`, it checks quantitative vs qualitative compatibility, allowed units, and that a phenomenon belongs to its type, so managers can trust anything the factory returns.

**Command** — each state change (`RecordMeasurementCommand`, `RecordCategoryObservationCommand`, `RejectObservationCommand`, `CreatePatientCommand`) implements `Command<T>`; `CommandLogService` executes it and writes a `CommandLogEntry` with a JSON payload, timestamp, and acting user (`staff`), exposed read-only at `/api/command-log`.

*(An `ObservationProcessor` / `ObservationProcessorDecorator` chain sits in front of persistence in `processor/`, ready for the Week 2 decorator pipeline.)*

## Run locally

```bash
cd backend && mvn spring-boot:run
```

API on port **8080**, SQLite at `backend/data/tracker.db`. Then open `frontend/index.html` (patients), `patient.html`, `catalogue.html`, `logs.html` — `app.js` targets `http://localhost:8080` on localhost and the Render URL otherwise.

## Docker

```bash
docker build -t tracker backend
```

```bash
docker run -p 8080:8080 -v $(pwd)/backend/data:/app/data tracker:latest
```

## Tests

```bash
cd backend && mvn test
```

## Stack

Java 17 · Spring Boot 3.3.5 (Web, Validation, Data JPA) · SQLite via `sqlite-jdbc` + Hibernate community dialect · Maven · multi-stage Docker · GitHub Actions (test → build → deploy to Render on `main`) · plain HTML/CSS/JS frontend.

## API

| Method | Path | Description |
|---|---|---|
| GET | `/api/patients`, `/api/patients/{id}` | List / get patients |
| POST | `/api/patients` | Create patient |
| GET | `/api/patients/{id}/observations` | Observations, newest first |
| POST | `/api/observations/measurement` | Record measurement |
| POST | `/api/observations/category` | Record category observation |
| POST | `/api/observations/{id}/reject` | Reject with reason |
| POST | `/api/patients/{id}/evaluate` | Run diagnostic rules |
| GET/POST/PUT/DELETE | `/api/phenomenon-types` | Phenomenon-type catalogue |
| GET/POST/PUT/DELETE | `/api/protocols` | Protocol catalogue |
| GET | `/api/command-log`, `/api/audit-log` | Command and audit logs |
