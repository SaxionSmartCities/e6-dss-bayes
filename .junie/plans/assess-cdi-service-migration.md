---
sessionId: session-261127-090831-39o2
---

# Requirements

### Outcome
Produce a concrete EJB-versus-CDI trade-off and a staged migration path; do not implement the migration as part of this planning task.

Compare retaining a small EJB timer with replacing it using a managed scheduler, and recommend a route. Preserve existing database, cleanup, and session behavior. Use a simple JUnit-based testing strategy without Arquillian.

# Technical Design

### Current state
- `DeviceService`, `UserService`, and `FileManager` are stateless EJBs injected into CDI/JSF callers. EJB default transactions provide meaningful behavior, including the multi-entity `saveDevice` operation.
- `FileManager` uses `@Schedule` for non-persistent daily cleanup at 19:15 and `SessionContext` for business-proxy invocation. Default REQUIRED transactions mean that invocation alone does not guarantee a separate transaction per file.
- `Resources` produces the container-managed entity manager; `persistence.xml` specifies the JTA datasource. `BusinessException` uses EJB-specific rollback semantics.
- `BayesBacking` is already CDI session-scoped, owns mutable native network state, and closes it on destruction; it is not a stateless migration candidate.

### Trade-off and migration path
Recommend CDI `@ApplicationScoped` services with explicit `@Transactional` boundaries, while initially retaining a thin EJB timer delegating to the CDI file service: this preserves container calendar scheduling with minimal operational change. Shared CDI instances must remain thread-safe, and normal-scope proxies must remain suitable for passivating callers.

Compare this with a CDI-only managed scheduler: removing the remaining timer EJB simplifies the component model but requires explicit calendar scheduling, lifecycle/shutdown, timezone and daylight-saving handling, restart and cluster behavior, and error handling. Jakarta Concurrency scheduling is not a direct portable equivalent of EJB calendar timers; establish a supported WildFly mechanism before recommending it. Neither option removes the need for JTA.

Specify migration in phases: inventory all EJB-dependent semantics and consumers; convert `DeviceService` and `UserService` with CDI scopes and transaction interception; separate `FileManager` cleanup trigger from transactional operations; migrate the file service while preserving checked-exception rollback and filesystem/database failure behavior. Audit `@ApplicationException` semantics and configure `rollbackOn` where required rather than assuming CDI honors EJB annotations. Preserve current REQUIRED transaction behavior unless a deliberate change is separately justified; avoid relying on self-invocation to trigger interceptors.

### Architecture
```mermaid
graph LR
JSF --> CDIService
EJBTimer --> CDIService
ManagedScheduler -. alternative .-> CDIService
CDIService --> JTA
JTA --> Database
CDIService --> Filesystem
```

### Risks
Filesystem changes are not transactional with database changes; preserve and document existing compensation limits rather than promise atomicity. Check transaction context on scheduler threads, lazy loading, exception propagation, session passivation and CDI proxy behavior in WildFly.

# Testing

### Migration validation strategy
- Use existing JUnit 5 for fast service unit tests with mocked collaborators and temporary directories; cover validation, cleanup selection, and filesystem error handling. These tests do not establish CDI, JTA, or EJB behavior.
- Use JUnit 5 and Maven Failsafe for a small opt-in black-box suite against a separately deployed WildFly application and disposable test database, without Arquillian. Exercise existing application interfaces; if an essential transaction or timer case is not externally observable, use a test-only deployment/harness excluded from the production WAR rather than exposing a production diagnostic endpoint.
- Verify CDI injection and session callers, CRUD and multi-entity commit/rollback, checked and runtime exceptions, transaction propagation, cleanup trigger configuration and lifecycle. Confirm file/database behavior on errors; do not assume per-file transaction isolation. Document server/database prerequisites and explicit commands for unit and integration runs.
- Plan removal of Arquillian dependencies, `arq-managed` and `arq-remote` profiles, configuration and placeholder `SampleIT` when replacing the test setup; retain any independently needed WildFly dependencies and configure Surefire/Failsafe explicitly as appropriate. `SmileTest` is a standalone native SMILE demonstration with a machine-specific library path and embedded license, not a JUnit test; keep it outside this migration's test suite and avoid depending on it.

# Delivery Steps

### ✓ Step 1: Assess EJB semantics and compare options
The trade-off identifies actual EJB dependencies and compares both scheduling approaches.

- Map the three services, their CDI callers, transaction boundaries and exception behavior.
- Compare a retained EJB timer against a supported managed scheduler, including operational and portability costs.
- Recommend a target while retaining the alternative and its prerequisites.

### ✓ Step 2: Define phased CDI migration and validation
A concrete migration roadmap preserves the application’s existing behavior.

- Specify CDI scopes, JTA interception, proxy boundaries and exception rollback handling for each service.
- Describe separating the cleanup trigger from file operations without assuming independent transactions.
- Define JUnit 5 unit checks and targeted black-box WildFly integration checks for persistence, scheduling, filesystem compensation and session passivation.
- Specify replacement of the Arquillian profiles and placeholder with a documented, opt-in Failsafe workflow; exclude the standalone native `SmileTest` from migration validation.