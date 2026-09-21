# Agent review notes

Findings from review agents. **Append only** — do not remove prior entries or renumber issues.  
Agents must **not** change application code; record issues here only.

Each finding has a global **`#N`** and a **status** in the heading (`[open]` / `[solved]`). Next agent: use `max(N) + 1`.

Prompt (one pass ID per session): [`AGENT_REVIEW_PROMPT.md`](AGENT_REVIEW_PROMPT.md)

## Pass checklist

Mark when a pass is finished (human or agent). Do not re-run a completed pass unless asked.

### Track D — Design

- [x] D1 Top-level package map
- [x] D2 Gateway CRUD surface
- [x] D3 Gateway clients & status
- [x] D4 Device CRUD surface
- [x] D5 Device state refresh
- [x] D6 Control models & validation/orchestration
- [ ] D7 Control encoders
- [ ] D8 Exceptions
- [ ] D9 Infrastructure
- [ ] D10 Appliances, web, config

### Track F — Functionality

- [ ] F1 Gateway CRUD
- [ ] F2 Gateway clients & status
- [ ] F3 Device CRUD
- [ ] F4 Command path
- [ ] F5 State refresh
- [ ] F6 Infrastructure
- [ ] F7 Appliances & web
- [ ] F8 Exception mapping

---

## Log

<!-- Append: ### #<N> [open] [PASS-ID] title -->
<!-- Next issue number = 1 + max existing #N in this Log -->

### #1 [solved] [D1] Duplicate live `device/refresh` and `device/state` trees
- **Issue:** 1
- **Status:** solved
- **Severity:** blocker
- **Where:** `manager/device/refresh/**` vs `manager/device/state/**` (plus dual `StateRefreshController` under `device/controller` and `device/state/controller`)
- **Finding:** Parallel Spring-stereotyped trees share the same type names (`GatewayRefreshGate/Worker`, `PortReadingApplier`, `DeviceStateRefreshService/Scheduler`, `StateRefreshController`); `refresh` also imports `device.state.service.DeviceStateService`, so the split is neither clean nor complete.
- **Why it matters:** Unclear ownership of state refresh, duplicate beans/endpoints risk, and a package boundary that cannot be reasoned about as one subsystem.
- **Suggestion:** Keep a single refresh/state package tree and delete or stop wiring the other.
- **Resolution:** Removed the reintroduced `device/refresh/**` tree and duplicate `device.controller.StateRefreshController`; state/refresh lives under top-level `manager/state/**` (HTTP `/state` is independent of device CRUD).
- **Agent/session:** D1-2026-09-21

### #2 [solved] [D1] Cycle between `gateway` and `control`
- **Issue:** 2
- **Status:** solved
- **Severity:** should-fix
- **Where:** `gateway/client/**` ↔ `control` (`EncodedCommand`/`CommandResponse` vs `Protocol`/`GatewayClientDispatcher`)
- **Finding:** Gateway clients depend on control payload/response types while control depends on gateway protocol/client dispatcher, forming a package cycle.
- **Why it matters:** Neither package can be understood or evolved as a one-way dependency; layering and testing boundaries blur.
- **Suggestion:** Move shared command transport types (or client abstractions) to a neutral lower package so `gateway` does not depend on `control`.
- **Resolution:** Relocated `EncodedCommand` and `MegaDCmdPayload` under `manager.gateway.client.payload` (and briefly `CommandResponse` under `gateway.client.response`). Dependency became one-way `control` → `gateway`; `CommandResponse` later moved to `manager.infrastructure.http` per #4.
- **Agent/session:** D1-2026-09-21

### #3 [solved] [D1] `gateway` depends on `device` for status readings
- **Issue:** 3
- **Status:** solved
- **Severity:** should-fix
- **Where:** `gateway/client/status/model/PortReading`, `MegaDPortStateParser`
- **Finding:** Gateway status model/parser imports `device.model.attributes.DeviceState`.
- **Why it matters:** Inverts expected aggregate direction (device should consume gateway readings, not the reverse) and couples protocol parsing to the device domain.
- **Suggestion:** Represent port digital state in gateway-local terms and map to `DeviceState` inside `device`.
- **Resolution:** Introduced `PortDigitalState` on `PortReading`; `MegaDPortStateParser` emits gateway-local digital values; `PortReadingApplier` maps to `DeviceState`. Gateway status no longer imports `device`.
- **Agent/session:** D1-2026-09-21

### #4 [solved] [D1] `infrastructure` depends on `control`
- **Issue:** 4
- **Status:** solved
- **Severity:** should-fix
- **Where:** `infrastructure/http/HttpExecutor`, `infrastructure/http/rest/RestHttpClient`
- **Finding:** Shared HTTP API returns `manager.control.model.response.CommandResponse`.
- **Why it matters:** Infrastructure sits below domain packages but imports a control-owned type, blocking clean bottom-up layering.
- **Suggestion:** Own a neutral HTTP result type in `infrastructure` (or a shared kernel) and adapt at the control/gateway boundary.
- **Resolution:** Moved `CommandResponse` to `manager.infrastructure.http`. After the #2 relocation it had lived under `gateway.client.response` (so the live smell was `infrastructure` → `gateway`); both are fixed — HTTP result is owned by infrastructure.
- **Agent/session:** D1-2026-09-21

### #5 [solved] [D1] `light` is the only category-specific top-level API package
- **Issue:** 5
- **Status:** solved
- **Severity:** nit
- **Where:** `manager/light/**`
- **Finding:** Ownership as a thin facade over `control` is clear, but no sibling packages exist for other device categories.
- **Why it matters:** Suggests either an incomplete vertical-slice convention or a one-off that may confuse future package placement.
- **Suggestion:** Decide whether category APIs live under `light`-style packages or under a single control/web API layer.
- **Resolution:** Category command APIs live under `manager.appliances.*` (lights at `manager.appliances.light`); HTTP is `POST /gateways/{gatewayId}/devices/lights/{deviceId}` with UUID identity. Generic `device` CRUD stays separate.
- **Agent/session:** D1-2026-09-21

### #6 [solved] [D2] Service leaks entities for refresh consumers
- **Issue:** 6
- **Status:** solved
- **Severity:** should-fix
- **Where:** `manager.gateway.service.GatewayService` (`findWithStateUpdatesEnabled`)
- **Finding:** CRUD-oriented service returns `List<GatewayEntity>` while other public methods return `GatewayDTO`, mixing HTTP CRUD API with an internal entity-supply API for refresh.
- **Why it matters:** Callers bind to the JPA model; SRP and layering blur, and entity shape changes ripple into refresh/device code.
- **Suggestion:** Expose a narrow read API (e.g. projection/DTO or package-local gateway lookup) instead of returning entities from the public CRUD service.
- **Resolution:** `findWithStateUpdatesEnabled()` stopped returning entities (initially `List<GatewayDTO>`). After #8 it returns `List<GatewayConnection>` for refresh/status; HTTP CRUD uses `GatewayDTO` / `GatewayWriteDTO`. Public gateway service API no longer exposes `GatewayEntity`.
- **Agent/session:** D2-2026-09-21

### #7 [solved] [D2] Repository escapes the gateway service boundary
- **Issue:** 7
- **Status:** solved
- **Severity:** should-fix
- **Where:** `manager.gateway.repository.GatewayRepository` (public Spring bean; no service-owned gateway resolution for other domains)
- **Finding:** Persistence is a first-class injectable API; other domains can (and do) load gateways via the repository instead of `GatewayService`.
- **Why it matters:** Not-found rules, mapping, and transaction boundaries can diverge; the service is not the single gateway access façade.
- **Suggestion:** Keep gateway persistence behind the service (or a dedicated gateway query port) so other domains do not depend on `GatewayRepository` directly.
- **Resolution:** `DeviceService` uses `GatewayService.requireExists` / `requireManaged` instead of `GatewayRepository`; gateway persistence is only injected in `GatewayService`.
- **Agent/session:** D2-2026-09-21

### #8 [solved] [D2] Read DTOs expose credentials
- **Issue:** 8
- **Status:** solved
- **Severity:** should-fix
- **Where:** `manager.gateway.model.dto.GatewayDTO` / `GatewayController` GET responses
- **Finding:** Same DTO used for create/update and list/get includes `credentials`, so reads return secrets with gateway data.
- **Why it matters:** Broadens credential exposure over the HTTP surface and couples “write input” with “read output” shapes.
- **Suggestion:** Split write vs read models (or omit/redact credentials on GET responses).
- **Resolution:** Split write vs read: HTTP read/responses use credential-free `GatewayDTO` (`credentialsConfigured` flag; briefly named `GatewayView` then restored to `*DTO` pattern per #18), `GatewayWriteDTO` / `GatewayPatchDTO` for write bodies, and internal `GatewayConnection` (credentials for refresh/status). Monolithic create/read DTO with secrets removed.
- **Agent/session:** D2-2026-09-21

### #9 [solved] [D2] `stateUpdatesEnabled` type mismatch across layers
- **Issue:** 9
- **Status:** solved
- **Severity:** should-fix
- **Where:** `GatewayWriteDTO` / `GatewayPatchDTO` (`Boolean`) vs `GatewayEntity` / `GatewayDTO` / `GatewayConnection`; `GatewayMapper.updateEntityFromWriteDto`
- **Finding:** Optional wrapper on write/patch DTOs vs primitive on the entity; full update mapping does not treat null like create’s `defaultValue = "false"`.
- **Why it matters:** PUT/create semantics for the flag are ambiguous and can fail or silently diverge at the Boolean→boolean boundary.
- **Suggestion:** Align nullability and update rules (require the field on PUT, or map null explicitly to a documented default).
- **Resolution:** Entity / `GatewayDTO` / `GatewayConnection` use `Boolean`; create and PUT both map null → `false` via MapStruct `defaultValue`; patch still ignores null.
- **Agent/session:** D2-2026-09-21

### #10 [solved] [D2] Protocol persisted with default enum ordinal mapping
- **Issue:** 10
- **Status:** solved
- **Severity:** nit
- **Where:** `manager.gateway.model.entity.GatewayEntity` (`protocol`)
- **Finding:** `Protocol` is a JPA field without an explicit `@Enumerated` strategy (defaults to ordinal).
- **Why it matters:** Reordering/inserting enum constants can corrupt stored protocol values.
- **Suggestion:** Persist `Protocol` as STRING (or an explicit stable code).
- **Resolution:** Added `@Enumerated(EnumType.STRING)` on `GatewayEntity.protocol`; same mapping applied to `DeviceEntity.type` and `DeviceEntity.state` (the only other entity enum fields).
- **Agent/session:** D2-2026-09-21

### #11 [solved] [D2] Mixed find/get naming on public service API
- **Issue:** 11
- **Status:** solved
- **Severity:** nit
- **Where:** `manager.gateway.service.GatewayService`
- **Finding:** Public methods mix `findAll` / `findWithStateUpdatesEnabled` with `getById` for similar lookup-style operations.
- **Why it matters:** Slightly muddies the service’s public contract and expectations around “empty vs not-found.”
- **Suggestion:** Standardize naming (e.g. `get*` for single-resource-or-throw, `find*` for queries).
- **Resolution:** Standardized service verbs: `find*` = lists/queries (and soft `Optional`); `get*` = singular DTO/model or throw; `require*` = internal entity/precondition or throw. Documented on `GatewayService`, `DeviceService`, `DeviceLevelService`. Existing method names already matched; aligned `DeviceController` HTTP handlers to `getAllDevices` / `getDeviceById` (mirroring `GatewayController`) so controllers don’t reuse service `find*` semantics.
- **Agent/session:** D2-2026-09-21

### #12 [solved] [D3] Duplicated MegaD URL assembly
- **Issue:** 12
- **Status:** solved
- **Severity:** should-fix
- **Where:** `manager/gateway/client/megad/MegaDGatewayClient` (~L33), `manager/gateway/client/status/megad/MegaDStatusReader` (~L29)
- **Finding:** Both build `http://{ip}/{credentials}/…` inline (command path vs `/?cmd=all`).
- **Why it matters:** Auth/path shape drift between exec and status if MegaD URL conventions change.
- **Suggestion:** Centralize MegaD base-URL construction in one helper inside the megad package.
- **Resolution:** Centralized URL build in `MegaDUrl`; `EncodedCommand.path()` / `MegaDCmdPayload` carry the path fragment (incl. `statusAll()` for `?cmd=all`). Removed status-reader SPI; refresh calls `GatewayClientDispatcher.exec` then `MegaDPortStateParser`.
- **Agent/session:** D3-2026-09-21

### #13 [solved] [D3] PortReading couples to device-domain DeviceState
- **Issue:** 13
- **Status:** solved
- **Severity:** should-fix
- **Where:** `manager/gateway/client/status/model/PortReading`, `…/status/megad/MegaDPortStateParser`
- **Finding:** Gateway status DTO/parser import and emit `manager.device.model.attributes.DeviceState`.
- **Why it matters:** Blurs gateway-client vs device layers; status reading becomes tied to device vocabulary before refresh mapping.
- **Suggestion:** Keep a gateway-local digital value on `PortReading` and map to `DeviceState` in the refresh layer.
- **Resolution:** Same as #3 — `PortDigitalState` on readings; map in `manager.state.refresh.PortReadingApplier`.
- **Agent/session:** D3-2026-09-21

### #14 [solved] [D3] Wrong-payload failure type vs dispatcher
- **Issue:** 14
- **Status:** solved
- **Severity:** nit
- **Where:** `manager/gateway/client/megad/MegaDGatewayClient` (~L28–30)
- **Finding:** Non-`MegaDCmdPayload` throws `IllegalArgumentException`; missing protocol throws `UnsupportedConfigurationException`.
- **Why it matters:** Callers/handlers see inconsistent failure taxonomy for “misconfigured protocol stack” cases (sealed `EncodedCommand` narrowing is otherwise fine).
- **Suggestion:** Align wrong-payload failures with the same configuration-exception family the dispatcher uses.
- **Resolution:** Option A replaced `instanceof` + `IllegalArgumentException` with an exhaustive sealed `switch` on `EncodedCommand` (only `MegaDCmdPayload` today). Wrong payload type is a compile-time gap when new permittees are added; missing protocol still throws `UnsupportedConfigurationException` from `GatewayClientDispatcher`.
- **Agent/session:** D3-2026-09-21

### #15 [solved] [D5] DeviceStateService bypassed DeviceService for persistence
- **Issue:** 15
- **Status:** solved
- **Severity:** should-fix
- **Where:** `manager.state.service.DeviceStateService` → `DeviceRepository`
- **Finding:** State package mutated devices via `DeviceRepository` instead of the device service façade.
- **Why it matters:** Device not-found / transaction rules can diverge from `DeviceService`; repository escapes the owning aggregate.
- **Suggestion:** Route state writes through `DeviceService`.
- **Resolution:** Removed `DeviceStateService`; `PortReadingApplier` calls `DeviceService.setState` / `applyLevel`.
- **Agent/session:** layering-2026-09-21

### #16 [solved] [D3] GatewayClient took GatewayEntity
- **Issue:** 16
- **Status:** solved
- **Severity:** should-fix
- **Where:** `GatewayClient` / `MegaDGatewayClient` / `GatewayClientDispatcher`
- **Finding:** Command path passed JPA `GatewayEntity` into HTTP clients while status already used `GatewayConnection`.
- **Why it matters:** Client layer coupled to persistence type for ip/credentials only.
- **Suggestion:** Use `GatewayConnection` for exec, matching status readers.
- **Resolution:** `exec(GatewayConnection, EncodedCommand)`; `DeviceControlService` loads connection via `GatewayService.getConnection`.
- **Agent/session:** layering-2026-09-21

### #17 [solved] [D4/D6] Control and refresh depended on DeviceEntity APIs
- **Issue:** 17
- **Status:** solved
- **Severity:** should-fix
- **Where:** `DeviceService.getEntityById` / `findEntitiesByGatewayId`; control encoders/validators; refresh worker/applier
- **Finding:** Public device service returned JPA entities; control and refresh bound to Hibernate types across packages.
- **Why it matters:** Persistence shape and lazy associations leak into control/refresh contracts.
- **Suggestion:** Expose non-JPA snapshots for cross-package use; keep entities inside device services.
- **Resolution:** Added `DeviceControlModel` / `DeviceRefreshModel`; `getForControl` / `findForRefresh` replace entity getters; encoders/validators/refresh use those models.
- **Agent/session:** layering-2026-09-21

### #18 [solved] [D2/D10] Client HTTP bodies must be `*DTO` (not View/infra types)
- **Issue:** 18
- **Status:** solved
- **Severity:** should-fix
- **Where:** `GatewayView`; `LightController` → `infrastructure.http.CommandResponse`
- **Finding:** Gateway read responses used a `*View` record while other API types used Lombok `@Value` `*DTO`; light command responses returned the infra gateway-HTTP result type directly to the SPA.
- **Why it matters:** Mixed naming/shape for client contracts; infra transport leaks onto the public API surface.
- **Suggestion:** Standardize outbound JSON on `*DTO` in `{domain}.model.dto` (or appliances DTO package); map infra results at the controller edge.
- **Resolution:** Replaced `GatewayView` with `@Value` `GatewayDTO` (`toDto` / `toDtoList`); `LightController` returns `CommandResponseDTO` mapped from infra `CommandResponse`. Frontend types renamed to match (`GatewayDTO`, `CommandResponseDTO`, `ErrorResponseDTO`).
- **Agent/session:** dto-2026-09-21

### #19 [open] [D4] DeviceDTO multiplexes write and read
- **Issue:** 19
- **Status:** open
- **Severity:** should-fix
- **Where:** `manager.device.model.dto.DeviceDTO`; `DeviceController` create/update
- **Finding:** One DTO is used for POST/PUT bodies and GET responses, with `@Null` on `id` / `gatewayId` / `state` / `level` / `lastNonZeroLevel` to block server-owned fields on write; gateway already split `GatewayWriteDTO` vs credential-free `GatewayDTO`.
- **Why it matters:** Write and read contracts stay coupled, so client-visible shape and validation rules for create/update cannot evolve independently of list/get.
- **Suggestion:** Introduce a write DTO (mirroring gateway) and keep `DeviceDTO` as the read/response model.
- **Agent/session:** D4-2026-09-21

### #20 [open] [D4] DeviceLevelService public API is entity-shaped
- **Issue:** 20
- **Status:** open
- **Severity:** should-fix
- **Where:** `manager.device.service.DeviceLevelService`
- **Finding:** Public methods accept/return `DeviceEntity` / `DeviceLevelEntity` (`create`, `applyLevel`, `getByDeviceId`, `findByDeviceId`) while `DeviceService` already hides entities behind DTOs and control/refresh models.
- **Why it matters:** A public Spring bean still exposes the JPA level aggregate, so callers can bind to persistence types and bypass the device façade’s non-entity contracts.
- **Suggestion:** Keep level mutations package-private or return non-JPA results, with entity types confined inside device services.
- **Agent/session:** D4-2026-09-21

### #21 [open] [D4] DeviceService create still requires GatewayEntity
- **Issue:** 21
- **Status:** open
- **Severity:** nit
- **Where:** `DeviceService.create` → `GatewayService.requireManaged`
- **Finding:** Device create loads a managed `GatewayEntity` solely to set the `@ManyToOne` association, so the device aggregate’s write path still depends on the gateway persistence type.
- **Why it matters:** Cross-aggregate coupling stays at the JPA entity boundary even though other device cross-package APIs moved to non-entity models.
- **Suggestion:** Prefer a gateway-id / reference association API if gateway should stop handing entities to device.
- **Agent/session:** D4-2026-09-21

### #22 [open] [D4] Unused DeviceRepository.findByName
- **Issue:** 22
- **Status:** open
- **Severity:** nit
- **Where:** `manager.device.repository.DeviceRepository` (`findByName`)
- **Finding:** Repository declares `findByName` but no production (or test) caller uses it; uniqueness is already `(gateway_id, name)`.
- **Why it matters:** Dead query surface suggests an incomplete uniqueness/lookup story and invites mistaken global-by-name use.
- **Suggestion:** Remove it or replace with a gateway-scoped lookup if that query is still needed.
- **Agent/session:** D4-2026-09-21

### #23 [open] [D5] Refresh worker hardcodes MegaD status path
- **Issue:** 23
- **Status:** open
- **Severity:** should-fix
- **Where:** `manager.state.refresh.GatewayRefreshWorker`
- **Finding:** Worker always `exec`s `MegaDCmdPayload.statusAll()` and parses with `MegaDPortStateParser`, ignoring `GatewayConnection.protocol` and any non-MegaD client.
- **Why it matters:** State refresh cannot extend to another protocol without rewriting the worker; orchestration owns MegaD details that belong behind a status/read abstraction.
- **Suggestion:** Dispatch status read/parse by protocol (or a small status port) so the worker stays protocol-agnostic.
- **Agent/session:** D5-2026-09-21

### #24 [open] [D5] Mixed Device* vs Gateway* naming in state package
- **Issue:** 24
- **Status:** open
- **Severity:** nit
- **Where:** `DeviceStateRefreshService` / `DeviceStateRefreshScheduler` vs `GatewayRefreshGate` / `GatewayRefreshWorker`
- **Finding:** Entry/scheduler types are named around “device state” while the gate/worker operate per gateway connection; the HTTP surface is `/state`.
- **Why it matters:** Unclear which aggregate owns refresh orchestration when scanning the package.
- **Suggestion:** Align type names to one story (gateway refresh vs device-state sync) matching the `/state` API.
- **Agent/session:** D5-2026-09-21

### #25 [open] [D5] Gate retains per-gateway maps with no eviction
- **Issue:** 25
- **Status:** open
- **Severity:** nit
- **Where:** `manager.state.refresh.GatewayRefreshGate` (`lastSuccess`, `backoffUntil`, `backoffDuration`, `inFlight`)
- **Finding:** Cooldown/backoff maps key by gateway UUID forever; deleting or disabling a gateway never clears entries.
- **Why it matters:** Long-lived process accumulates stale gate bookkeeping and makes lifecycle of refresh policy harder to reason about.
- **Suggestion:** Evict on gateway removal/disable or bound the maps’ lifetime explicitly.
- **Agent/session:** D5-2026-09-21

### #26 [open] [D5] Worker bundles fetch, device load, and apply
- **Issue:** 26
- **Status:** open
- **Severity:** nit
- **Where:** `GatewayRefreshWorker.refresh`
- **Finding:** One method performs gateway exec, parse, `findForRefresh`, and `applier.applyAll`; the service only submits gated runnables.
- **Why it matters:** Refresh “orchestration” is split awkwardly—service is a thin fan-out while the worker is the real multi-step use case, which complicates testing and swapping the status step.
- **Suggestion:** Keep gate+service as scheduling only and isolate status-fetch behind a collaborator the worker (or a use-case type) calls before apply.
- **Agent/session:** D5-2026-09-21

### #27 [open] [D6] Validator dispatcher silently skips missing keys
- **Issue:** 27
- **Status:** open
- **Severity:** should-fix
- **Where:** `manager.control.service.component.validation.dispatcher.CommandValidatorDispatcher`
- **Finding:** When no `CommandValidator` is registered for `EncoderKey`, `validate` is a no-op; the encoder dispatcher throws `UnsupportedConfigurationException` for the same missing key.
- **Why it matters:** New protocol/device pairs can encode/send without protocol-specific checks if someone forgets a validator bean; fail-open validation undercuts the OCP registry story.
- **Suggestion:** Fail closed (or require an explicit no-op validator) when no validator matches the key.
- **Agent/session:** D6-2026-09-21

### #28 [open] [D6] SwitchCommandMapper sits in model but serves the HTTP edge
- **Issue:** 28
- **Status:** open
- **Severity:** should-fix
- **Where:** `manager.control.model.cmd.mapper.SwitchCommandMapper`; used from `LightController`
- **Finding:** A Spring `@Component` under `control.model` maps wire `SwitchAction` ↔ domain `SwitchCommand`, while appliances own the HTTP DTO; `toAction` has no production callers.
- **Why it matters:** Blurs model vs API-adapter placement and leaves a dead reverse mapping beside the live request path.
- **Suggestion:** Move request mapping next to the appliances/API layer and drop or relocate unused reverse mapping.
- **Agent/session:** D6-2026-09-21

### #29 [open] [D6] DeviceControlService API is SwitchCommand-specific
- **Issue:** 29
- **Status:** open
- **Severity:** nit
- **Where:** `manager.control.service.DeviceControlService.exec`
- **Finding:** Generically named control service accepts only sealed `SwitchCommand` (TurnOn/TurnOff), so non-switch device commands cannot share this orchestration entry without widening or duplicating the service.
- **Why it matters:** Command-model cohesion and service naming disagree; extension toward other command families is unclear.
- **Suggestion:** Rename to switch-oriented API or introduce a broader command type the orchestrator accepts.
- **Agent/session:** D6-2026-09-21

### #30 [open] [D6] Validation SPI keys off encoder package type
- **Issue:** 30
- **Status:** open
- **Severity:** nit
- **Where:** `CommandValidator.key()` → `manager.control.encoder.key.EncoderKey`
- **Finding:** Protocol/type validators live under `service/.../validation` but identify themselves with `EncoderKey` from the encoder package.
- **Why it matters:** Validation cannot be understood without the encoder key concept, tightening an otherwise separate OCP registry to encoding nomenclature.
- **Suggestion:** Share a neutral control key type (or rename) owned above both encoder and validator registries.
- **Agent/session:** D6-2026-09-21
