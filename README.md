# Patient Observation Tracker

[![CI](https://github.com/abirami2k1/Patient-Observations-Tracker/actions/workflows/ci.yml/badge.svg)](https://github.com/abirami2k1/Patient-Observations-Tracker/actions/workflows/ci.yml)

A small clinical-record system based on Fowler's *Analysis Patterns* Observations & Measurements: clinical staff record **measurements** (numeric value + unit) and **category observations** (present/absent for a qualitative phenomenon) against patients, evaluate them with diagnostic rules, and keep a full command + audit trail.

**Live:**

- API — <https://patient-observations-tracker.onrender.com>
- UI — <https://abirami2k1.github.io/Patient-Observations-Tracker/>

The API is on Render's free tier, so it sleeps after ~15 minutes idle; the first request after that takes roughly a minute to wake it.

## Intent covered

### Week 1

- **F1–F5** — patient CRUD/list; phenomenon-type catalogue (knowledge level: quantitative units vs qualitative phenomena); protocol catalogue with accuracy rating; recording measurements and category observations with both recording and applicability timestamps.
- **F6** — "Evaluate rules" runs active associative functions over a patient's active observations and returns inferred concepts; inferences are shown, never auto-saved.
- **F7–F8** — reverse-chronological observation list; reject with a reason, kept visible for audit but excluded from evaluation.
- The knowledge level (`PhenomenonType`, `Phenomenon`, `Protocol`, `AssociativeFunction`) is only ever edited by staff through the catalogue — never as a side effect of recording an observation.
- Four-layer separation is enforced: `controller/` (HTTP + DTOs only) → `manager/` (use-case orchestration, events) → `engine/` (replaceable algorithms) → `resource/` (JPA access). Engines do not call engines; ResourceAccess does not publish events.

### Week 2

- **Change 1 — selectable diagnosis strategies.** `WeightedScoringStrategy` joins `SimpleConjunctiveStrategy`; each `AssociativeFunction` carries a per-argument weight and a threshold, plus a `strategyType` enum. `DiagnosisEngine` picks the strategy at evaluation time from a `Map<StrategyType, DiagnosisStrategy>` built in `config/DiagnosisStrategyConfig`. Evaluation results report the strategy used and the contributing evidence.
- **Change 2 — decoratable processing pipeline.** `UnitValidationDecorator`, `AnomalyFlaggingDecorator`, and `AuditStampingDecorator` wrap `BaseObservationProcessor` behind the `ObservationProcessor` interface. Unit validation moved out of the factory; anomalous values are persisted with a flag rather than rejected.
- **Change 3 — multi-user and undo.** A `TrackerUser` table (`CLINICIAN` / `ADMIN`) replaces the hard-coded `staff` user, selected through a login dropdown. `Command` gains `undo()`, and `POST /api/command-log/{id}/undo` reverses a logged command — single-level, only by the user who executed it.
- **Change 4 — concept hierarchy and propagation.** `Phenomenon` gains a nullable `parentConcept`. `PropagationListener` joins the existing Observer framework: a `PRESENT` observation infers `PRESENT` for ancestors, an `ABSENT` one infers `ABSENT` for descendants. Inferred observations carry `source = INFERRED` and are excluded from rule evaluation to prevent circular inference.

## Design patterns

**Strategy** — `engine/DiagnosisEngine` evaluates rules through the `strategy/DiagnosisStrategy` interface (`evaluate(rule, observations)`). `SimpleConjunctiveStrategy` fires only when every argument concept is present; `WeightedScoringStrategy` fires when the summed weights of present concepts exceed the rule's threshold. The engine holds a `Map<StrategyType, DiagnosisStrategy>` injected by `config/DiagnosisStrategyConfig` and selects per rule, so adding a third strategy means adding a class and a map entry — the engine's loop is untouched.

**Observer** — `manager/ObservationManager` publishes `ObservationSavedEvent` via Spring's `ApplicationEventPublisher` on every create/reject. `listener/AuditLogListener` appends to the audit log, `listener/RuleEvaluationListener` re-evaluates rules for the affected patient, and `listener/PropagationListener` walks the concept hierarchy to infer ancestor/descendant observations. None is known to the save path, which is why Week 2's propagation requirement was a pure addition.

**Factory** — `factory/ObservationFactory` is the only place `Measurement` and `CategoryObservation` are constructed. It checks quantitative vs qualitative compatibility and that a phenomenon belongs to its type, and stamps the `source` flag; unit checking now lives in `UnitValidationDecorator` instead, per Week 2. Managers can trust anything the factory returns.

**Command** — each state change (`RecordMeasurementCommand`, `RecordCategoryObservationCommand`, `RejectObservationCommand`, `CreatePatientCommand`) implements `Command<T>` with `execute()` and `undo()`. `CommandLogService` executes it and writes a `CommandLogEntry` with a JSON payload, timestamp, acting user, and an `undone` flag; the undo path calls back into `CommandUndoService` rather than duplicating manager logic. `CreatePatientCommand.undo()` throws `UnsupportedOperationException` by design.

**Decorator** — `processor/ObservationProcessorDecorator` holds a delegate and forwards `process(ObservationRequest)` by default; each concrete decorator overrides only what it adds. The chain is assembled by Spring constructor injection rather than the literal `new`-nesting shown in the spec, which gives the same ordering — audit stamping outermost, then anomaly flagging, then unit validation, then the base processor — while letting `AuditStampingDecorator` inject the `Clock` and `UserContextService` it needs.

## Run locally

```bash
cd backend && mvn spring-boot:run
```

API on port **8080**, SQLite at `backend/data/tracker.db`. Then open `frontend/index.html` (patients), `patient.html`, `catalogue.html`, `logs.html` — `app.js` targets `http://localhost:8080` on localhost and the Render URL otherwise.

Build and test with Java 17. On a newer JDK, Mockito's inline mock maker cannot instrument `BaseObservationProcessor` and the decorator tests error out:

```bash
JAVA_HOME=$(/usr/libexec/java_home -v 17) mvn test
```

## Docker

```bash
docker build -t tracker backend
```

```bash
docker run -p 8080:8080 -v $(pwd)/backend/data:/app/data tracker:latest
```

The volume mount keeps the SQLite file across restarts. The image also ships a seed `data/tracker.db` so a fresh container starts with sample patients, phenomenon types, and observations; mounting a volume over `/app/data` takes precedence over it.

## Tests

```bash
cd backend && mvn test
```

32 unit tests, JUnit 5 + Mockito, no `@SpringBootTest`: observation factory validation, both diagnosis strategies, the command objects and undo, the three decorators, and the audit/rule/propagation listeners.

## Deployment

The `main` branch deploys automatically:

- **Backend** — Render Web Service, Docker environment, root directory `backend`. `server.port` binds to Render's `$PORT`, defaulting to 8080 locally.
- **Frontend** — GitHub Pages via `.github/workflows/pages.yml`, publishing the `frontend/` directory.

CI (`.github/workflows/ci.yml`) runs test → build → deploy, with the deploy job gated on `main`.

## Stack

Java 17 · Spring Boot 3.3.5 (Web, Validation, Data JPA) · SQLite via `sqlite-jdbc` + Hibernate community dialect · Maven · multi-stage Docker · GitHub Actions · plain HTML/CSS/JS frontend.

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
| GET | `/api/phenomena` | List phenomena |
| PUT | `/api/phenomena/{id}/parent` | Set parent concept |
| GET | `/api/associative-functions` | List diagnostic rules |
| PUT | `/api/associative-functions/{id}/strategy` | Set a rule's strategy |
| GET | `/api/users` | List users / current user |
| POST | `/api/login` | Select acting user |
| GET | `/api/command-log`, `/api/audit-log` | Command and audit logs |
| POST | `/api/command-log/{id}/undo` | Undo a logged command |
