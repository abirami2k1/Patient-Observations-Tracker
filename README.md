# Patient Observation Tracker

Record measurements and category observations for patients, maintain a catalogue of phenomenon types and concepts, and run associative rules to infer higher-level concepts. 

## Source and deploy

| Resource | Link |
|:---|:---|
| Backend (`week2`) | [github.com/Abisara-P532-SPRING2026/Project3-Backend](https://github.com/Abisara-P532-SPRING2026/Project3-Backend/tree/week2) |
| Frontend (`week2`) | [github.com/Abisara-P532-SPRING2026/Project3-Frontend](https://github.com/Abisara-P532-SPRING2026/Project3-Frontend/tree/week2) |
| API | [project3-backend-1-y1d6.onrender.com](https://project3-backend-1-y1d6.onrender.com) |
| UI (GitHub Pages) | [abisara-p532-spring2026.github.io/Project3-Frontend](https://abisara-p532-spring2026.github.io/Project3-Frontend/) |

The hosted frontend’s `app.js` targets the Render API when the host is not localhost.

**Stack:** Java 17, Spring Boot 3.3, Spring Web + Validation + Data JPA, Hibernate SQLite dialect, SQLite JDBC, Jackson, Maven, Docker, GitHub Actions (test + Docker build), HTML/CSS/JS in `Project3-Frontend/`.

## Architecture

Four layers keep responsibilities separated. **RestControllers** map HTTP to DTOs (`ObservationController`, `PatientController`, `DiagnosisController`, etc.) and should not own business rules. **Managers** orchestrate flows (`ObservationManager`, `PatientManager`, `CatalogueManager`, `LogManager`): commands, processor input, domain events, and calls into persistence abstractions. **Engines** hold reusable algorithms (`DiagnosisEngine`, `ObservationValidationEngine`), e.g. rule evaluation independent of how observations were loaded. **ResourceAccess** wraps JPA so entity and `save`/`find` details stay in one place. Some controllers still do a bit of wiring (`DiagnosisController` loads rules and observations; `AssociativeFunctionController` updates strategy fields inline), but the overall shape holds.

## Design patterns

**Strategy:** `DiagnosisEngine` resolves a `DiagnosisStrategy` from `DiagnosisStrategyConfig`’s `Map<StrategyType, DiagnosisStrategy>`. `SimpleConjunctiveStrategy` and `WeightedScoringStrategy` implement the same contract (`evaluate`, `evidence`) so per-rule strategy changes do not rewrite the engine loop.

**Observer:** `ObservationManager` publishes `ObservationSavedEvent`. `AuditLogListener`, `RuleEvaluationListener`, and `PropagationListener` react without bloating the save path—Week 2 propagation plugged in as another listener.

**Factory:** `ObservationFactory` builds `Measurement` / `CategoryObservation` after `ObservationValidationEngine` enforces quantitative vs qualitative rules and phenomenon membership on its type.

**Command:** `RecordMeasurementCommand`, `RecordCategoryObservationCommand`, and `RejectObservationCommand` implement `Command<T>`; `CommandLogService` executes, logs JSON payloads (including observation id when known), and `undo` dispatches via `CommandUndoService`. Undo still depends on payload shape rather than structured fields on `CommandLogEntry` (noted in the Week 2 retrospective).

**Decorator:** `ObservationProcessor` chain: `AuditStampingDecorator` → `AnomalyFlaggingDecorator` → `UnitValidationDecorator` → `BaseObservationProcessor`, so cross-cutting behavior composes instead of one oversized save method.

## Run locally

From `Project3-Backend/`, optionally create `data/` for SQLite, then `mvn spring-boot:run` (port **8080**). Open files under `Project3-Frontend/` in a browser or serve them; locally, `app.js` uses `http://localhost:8080`.

## Tests

`mvn test` in `Project3-Backend/` runs unit tests (Mockito / plain `new`, no `@SpringBootTest`): strategies and `DiagnosisEngine`, the observation decorator stack, command payloads and undo, `ObservationFactory`, and listeners such as `PropagationListener` and `AuditLogListener`.

## Docker

From `Project3-Backend/` (where the `Dockerfile` is):

```
docker build -t tracker .
docker run -p 8080:8080 -v $(pwd)/data:/app/data tracker:latest
```

SQLite defaults to `./data/tracker.db` in `application.properties`, matching `/app/data` in the container.

## API

| Method | Path | What it does |
|--------|------|----------------|
| GET | `/` | JSON name / status |
| GET | `/api/patients` | List patients |
| GET | `/api/patients/{id}` | Get patient |
| POST | `/api/patients` | Create patient |
| GET | `/api/patients/{id}/observations` | List observations |
| POST | `/api/observations/measurement` | Record measurement |
| POST | `/api/observations/category` | Record category observation |
| POST | `/api/observations/{id}/reject` | Reject observation |
| POST | `/api/patients/{id}/evaluate` | Inference with evidence (per-rule strategy) |
| GET | `/api/protocols` | List protocols |
| POST | `/api/protocols` | Create protocol |
| PUT | `/api/protocols/{id}` | Update protocol |
| DELETE | `/api/protocols/{id}` | Delete protocol |
| GET | `/api/phenomenon-types` | List types and phenomena |
| POST | `/api/phenomenon-types` | Create type |
| PUT | `/api/phenomenon-types/{id}` | Update type |
| DELETE | `/api/phenomenon-types/{id}` | Delete type |
| GET | `/api/phenomena` | List phenomena |
| PUT | `/api/phenomena/{id}/parent` | Set or clear parent concept |
| GET | `/api/associative-functions` | List rules, strategy, weights |
| PUT | `/api/associative-functions/{id}/strategy` | Update strategy / threshold |
| GET | `/api/users` | List users (highlights current cookie user) |
| POST | `/api/login` | Set `tracker_user_id` cookie |
| GET | `/api/command-log` | Command log |
| POST | `/api/command-log/{id}/undo` | Undo (same user only) |
| GET | `/api/audit-log` | Audit log |

