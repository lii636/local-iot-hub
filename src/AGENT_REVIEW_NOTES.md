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
- [x] D7 Control encoders
- [x] D8 Exceptions
- [x] D9 Infrastructure
- [x] D10 Appliances, web, config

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

### #19 [solved] [D4] DeviceDTO multiplexes write and read
- **Issue:** 19
- **Status:** solved
- **Severity:** should-fix
- **Where:** `manager.device.model.dto.DeviceDTO`; `DeviceController` create/update
- **Finding:** One DTO is used for POST/PUT bodies and GET responses, with `@Null` on `id` / `gatewayId` / `state` / `level` / `lastNonZeroLevel` to block server-owned fields on write; gateway already split `GatewayWriteDTO` vs credential-free `GatewayDTO`.
- **Why it matters:** Write and read contracts stay coupled, so client-visible shape and validation rules for create/update cannot evolve independently of list/get.
- **Suggestion:** Introduce a write DTO (mirroring gateway) and keep `DeviceDTO` as the read/response model.
- **Resolution:** Split write vs read to match gateway: HTTP read/responses use `DeviceDTO`; POST/PUT bodies use `DeviceWriteDTO` (client fields only; `@Null` on `id`); PATCH stays on `DevicePatchDTO`. Mapper/service/controller and web `DeviceWriteDTO` aligned with the gateway pattern.
- **Agent/session:** D4-2026-09-24

### #20 [solved] [D4] DeviceLevelService public API is entity-shaped
- **Issue:** 20
- **Status:** solved
- **Severity:** should-fix
- **Where:** `manager.device.service.DeviceLevelService`
- **Finding:** Public methods accept/return `DeviceEntity` / `DeviceLevelEntity` (`create`, `applyLevel`, `getByDeviceId`, `findByDeviceId`) while `DeviceService` already hides entities behind DTOs and control/refresh models.
- **Why it matters:** A public Spring bean still exposes the JPA level aggregate, so callers can bind to persistence types and bypass the device façade’s non-entity contracts.
- **Suggestion:** Keep level mutations package-private or return non-JPA results, with entity types confined inside device services.
- **Resolution:** Made `DeviceLevelService` package-private with a void/ID API (`applyLevel`, `deleteByDeviceId`); dropped unused entity-returning `create` / `findByDeviceId` / `getByDeviceId`. Cross-package callers stay on `DeviceService.applyLevel`.
- **Agent/session:** D4-2026-09-21

### #21 [solved] [D4] DeviceService create still requires GatewayEntity
- **Issue:** 21
- **Status:** solved
- **Severity:** nit
- **Where:** `DeviceService.create` → `GatewayService.requireManaged`
- **Finding:** Device create loads a managed `GatewayEntity` solely to set the `@ManyToOne` association, so the device aggregate’s write path still depends on the gateway persistence type.
- **Why it matters:** Cross-aggregate coupling stays at the JPA entity boundary even though other device cross-package APIs moved to non-entity models.
- **Suggestion:** Prefer a gateway-id / reference association API if gateway should stop handing entities to device.
- **Resolution:** Replaced `DeviceEntity.gateway` (`@ManyToOne GatewayEntity`) with `gatewayId` (`UUID`); create uses `requireExists` + `setGatewayId`. Control protocol comes from `GatewayService.getById`. Removed `GatewayService.requireManaged`.
- **Agent/session:** D4-2026-09-21

### #22 [solved] [D4] Unused DeviceRepository.findByName
- **Issue:** 22
- **Status:** solved
- **Severity:** nit
- **Where:** `manager.device.repository.DeviceRepository` (`findByName`)
- **Finding:** Repository declares `findByName` but no production (or test) caller uses it; uniqueness is already `(gateway_id, name)`.
- **Why it matters:** Dead query surface suggests an incomplete uniqueness/lookup story and invites mistaken global-by-name use.
- **Suggestion:** Remove it or replace with a gateway-scoped lookup if that query is still needed.
- **Resolution:** Removed unused `findByName`; uniqueness remains `(gateway_id, name)` only.
- **Agent/session:** D4-2026-09-21

### #23 [solved] [D5] Refresh worker hardcodes MegaD status path
- **Issue:** 23
- **Status:** solved
- **Severity:** should-fix
- **Where:** `manager.state.refresh.GatewayRefreshWorker`
- **Finding:** Worker always `exec`s `MegaDCmdPayload.statusAll()` and parses with `MegaDPortStateParser`, ignoring `GatewayConnection.protocol` and any non-MegaD client.
- **Why it matters:** State refresh cannot extend to another protocol without rewriting the worker; orchestration owns MegaD details that belong behind a status/read abstraction.
- **Suggestion:** Dispatch status read/parse by protocol (or a small status port) so the worker stays protocol-agnostic.
- **Resolution:** Added `GatewayStatusReader` + `GatewayStatusDispatcher` (protocol-keyed, fail-closed); MegaD impl owns `statusAll` + parse. Worker calls the status dispatcher only.
- **Agent/session:** D5-2026-09-21

### #24 [solved] [D5] Mixed Device* vs Gateway* naming in state package
- **Issue:** 24
- **Status:** solved
- **Severity:** nit
- **Where:** `DeviceStateRefreshService` / `DeviceStateRefreshScheduler` vs `GatewayRefreshGate` / `GatewayRefreshWorker`
- **Finding:** Entry/scheduler types are named around “device state” while the gate/worker operate per gateway connection; the HTTP surface is `/state`.
- **Why it matters:** Unclear which aggregate owns refresh orchestration when scanning the package.
- **Suggestion:** Align type names to one story (gateway refresh vs device-state sync) matching the `/state` API.
- **Resolution:** Renamed to `GatewayRefreshService` / `GatewayRefreshScheduler`; HTTP path remains `/state`.
- **Agent/session:** D5-2026-09-21

### #25 [solved] [D5] Gate retains per-gateway maps with no eviction
- **Issue:** 25
- **Status:** solved
- **Severity:** nit
- **Where:** `manager.state.refresh.GatewayRefreshGate` (`lastSuccess`, `backoffUntil`, `backoffDuration`, `inFlight`)
- **Finding:** Cooldown/backoff maps key by gateway UUID forever; deleting or disabling a gateway never clears entries.
- **Why it matters:** Long-lived process accumulates stale gate bookkeeping and makes lifecycle of refresh policy harder to reason about.
- **Suggestion:** Evict on gateway removal/disable or bound the maps’ lifetime explicitly.
- **Resolution:** `GatewayRefreshGate.evict(UUID)` clears bookkeeping; `GatewayService` publishes `GatewayRefreshClearedEvent` on delete and when `stateUpdatesEnabled` flips to false (avoids `gateway`→`state` package cycle).
- **Agent/session:** D5-2026-09-21

### #26 [solved] [D5] Worker bundles fetch, device load, and apply
- **Issue:** 26
- **Status:** solved
- **Severity:** nit
- **Where:** `GatewayRefreshWorker.refresh`
- **Finding:** One method performs gateway exec, parse, `findForRefresh`, and `applier.applyAll`; the service only submits gated runnables.
- **Why it matters:** Refresh “orchestration” is split awkwardly—service is a thin fan-out while the worker is the real multi-step use case, which complicates testing and swapping the status step.
- **Suggestion:** Keep gate+service as scheduling only and isolate status-fetch behind a collaborator the worker (or a use-case type) calls before apply.
- **Resolution:** Status fetch isolated behind `GatewayStatusDispatcher`; worker keeps device load + apply only.
- **Agent/session:** D5-2026-09-21

### #27 [solved] [D6] Validator dispatcher silently skips missing keys
- **Issue:** 27
- **Status:** solved
- **Severity:** should-fix
- **Where:** `manager.control.service.component.validation.dispatcher.CommandValidatorDispatcher`
- **Finding:** When no `CommandValidator` is registered for `EncoderKey`, `validate` is a no-op; the encoder dispatcher throws `UnsupportedConfigurationException` for the same missing key.
- **Why it matters:** New protocol/device pairs can encode/send without protocol-specific checks if someone forgets a validator bean; fail-open validation undercuts the OCP registry story.
- **Suggestion:** Fail closed (or require an explicit no-op validator) when no validator matches the key.
- **Resolution:** Validator dispatcher throws `UnsupportedConfigurationException` on missing key; added explicit `MegaDSimpleLightCommandValidator` no-op. Encoder/validator/client dispatchers unified: missing → `UnsupportedConfigurationException`, duplicate registration → `IllegalStateException`.
- **Agent/session:** D6-2026-09-21

### #28 [solved] [D6] SwitchCommandMapper sits in model but serves the HTTP edge
- **Issue:** 28
- **Status:** solved
- **Severity:** should-fix
- **Where:** `manager.control.model.cmd.mapper.SwitchCommandMapper`; used from `LightController`
- **Finding:** A Spring `@Component` under `control.model` maps wire `SwitchAction` ↔ domain `SwitchCommand`, while appliances own the HTTP DTO; `toAction` has no production callers.
- **Why it matters:** Blurs model vs API-adapter placement and leaves a dead reverse mapping beside the live request path.
- **Suggestion:** Move request mapping next to the appliances/API layer and drop or relocate unused reverse mapping.
- **Resolution:** Moved to `manager.appliances.light.mapper.SwitchCommandMapper`; removed unused `toAction`.
- **Agent/session:** D6-2026-09-21

### #29 [solved] [D6] DeviceControlService API is SwitchCommand-specific
- **Issue:** 29
- **Status:** solved
- **Severity:** nit
- **Where:** `manager.control.service.DeviceControlService.exec`
- **Finding:** Generically named control service accepts only sealed `SwitchCommand` (TurnOn/TurnOff), so non-switch device commands cannot share this orchestration entry without widening or duplicating the service.
- **Why it matters:** Command-model cohesion and service naming disagree; extension toward other command families is unclear.
- **Suggestion:** Rename to switch-oriented API or introduce a broader command type the orchestrator accepts.
- **Resolution:** Renamed to `SwitchControlService` (still accepts `SwitchCommand`).
- **Agent/session:** D6-2026-09-21

### #30 [solved] [D6] Validation SPI keys off encoder package type
- **Issue:** 30
- **Status:** solved
- **Severity:** nit
- **Where:** `CommandValidator.key()` → `manager.control.encoder.key.EncoderKey`
- **Finding:** Protocol/type validators live under `service/.../validation` but identify themselves with `EncoderKey` from the encoder package.
- **Why it matters:** Validation cannot be understood without the encoder key concept, tightening an otherwise separate OCP registry to encoding nomenclature.
- **Suggestion:** Share a neutral control key type (or rename) owned above both encoder and validator registries.
- **Resolution:** Replaced with `manager.control.key.ControlKey` shared by encoder and validator registries.
- **Agent/session:** D6-2026-09-21

### #31 [solved] [D7] CommandEncoder SPI is SwitchCommand-only
- **Issue:** 31
- **Status:** solved
- **Severity:** should-fix
- **Where:** `manager.control.encoder.cmd.CommandEncoder`
- **Finding:** Generically named `CommandEncoder` / dispatcher accept only sealed `SwitchCommand`, so protocol×device OCP via `EncoderKey` does not extend to non-switch command families without widening or parallel SPIs.
- **Why it matters:** Encoder extension points advertise open registration while the encode contract is hard-wired to one command taxonomy.
- **Suggestion:** Rename to switch-oriented types or introduce a broader command input the encoder SPI accepts.
- **Resolution:** Renamed to `SwitchCommandEncoder` / `SwitchCommandEncoderDispatcher` keyed by `ControlKey`.
- **Agent/session:** D7-2026-09-24

### #32 [solved] [D7] Encoder payloads are MegaD HTTP path strings
- **Issue:** 32
- **Status:** solved
- **Severity:** should-fix
- **Where:** `CommandEncoder` → `EncodedCommand.path()`; `MegaDSimpleLightEncoder` / `MegaDDimmableLightEncoder`
- **Finding:** MegaD light encoders build raw query fragments (`?cmd=…`, `?pt=…&pwm=…`) and the shared return type’s only method is `path()`, so the generic encoder→client boundary is URL/query-shaped rather than protocol-neutral.
- **Why it matters:** A second protocol cannot reuse the encoder API without either faking a “path” or changing the sealed payload contract used by all encoders.
- **Suggestion:** Keep MegaD query assembly in megad encoders but widen `EncodedCommand` (or adapters) so the encoder SPI does not imply HTTP path semantics.
- **Resolution:** EncodedCommand is a sealed marker with no `path()`; MegaD path lives on `MegaDCmdPayload` only; MegaD client reads path from that permittee.
- **Agent/session:** D7-2026-09-24

### #33 [solved] [D7] Duplicate EncoderKey registration is silent
- **Issue:** 33
- **Status:** solved
- **Severity:** nit
- **Where:** `manager.control.encoder.cmd.dispatcher.CommandEncoderDispatcher` constructor
- **Finding:** Registry `put` overwrites on colliding `EncoderKey` with no duplicate detection, so two beans for the same key leave last-wins behavior.
- **Why it matters:** Mis-registered encoders fail opaquely at runtime instead of at wiring time.
- **Suggestion:** Fail fast on duplicate keys when building the registry map.
- **Resolution:** Encoder, validator, and gateway-client dispatchers all throw `IllegalStateException` on duplicate registration (done with #27 dispatcher unification).
- **Agent/session:** D7-2026-09-24

### #34 [solved] [D7] Dimmable encoder owns level precondition
- **Issue:** 34
- **Status:** solved
- **Severity:** nit
- **Where:** `MegaDDimmableLightEncoder` (`TurnOn` → `orElseThrow(IllegalArgumentException)`)
- **Finding:** Encoder throws `IllegalArgumentException` when `TurnOn.level` is empty, mixing encode with a command-shape guard that belongs with validation and using a different failure type than the dispatcher’s `UnsupportedConfigurationException`.
- **Why it matters:** Callers see inconsistent error taxonomy, and the encoder SPI absorbs validation responsibility.
- **Suggestion:** Require a present level before encode (validator) and keep the encoder assume-valid.
- **Resolution:** Encoder uses `level.get()` (assume-valid); level presence stays in `MegaDDimmableLightCommandValidator`.
- **Agent/session:** D7-2026-09-24

### #35 [solved] [D8] Config gaps share 400 with client input errors
- **Issue:** 35
- **Status:** solved
- **Severity:** should-fix
- **Where:** `GlobalExceptionHandler.handleDomainException`
- **Finding:** `UnsupportedConfigurationException` is handled in the same 400 bucket as `InvalidSwitchActionException` / `InvalidDeviceCategoryException` / `UnsupportedCommandException`, so missing encoder/client registration looks like a bad request.
- **Why it matters:** Clients and operators cannot tell misconfiguration from invalid input by status; the taxonomy’s “Unsupported*” vs “Invalid*” split is erased at the HTTP edge.
- **Suggestion:** Map configuration/registry gaps to a distinct status (or error kind) from client-validation failures.
- **Resolution:** `UnsupportedConfigurationException` maps to HTTP 501 with opaque code `unsupported_configuration`.
- **Agent/session:** D8-2026-09-24

### #36 [solved] [D8] IllegalArgumentException falls through to 500
- **Issue:** 36
- **Status:** solved
- **Severity:** should-fix
- **Where:** `GlobalExceptionHandler` (no `IllegalArgumentException` handler); throw sites e.g. `DeviceLevelService`, `MegaDDimmableLightEncoder`
- **Finding:** Domain/precondition failures still throw JDK `IllegalArgumentException`, which is only caught by the generic `Exception` → 500 path, while parallel domain types map to 400.
- **Why it matters:** Client-fault or assume-valid breaches surface as unexpected server errors and bypass the intentional domain taxonomy.
- **Suggestion:** Prefer domain exception types (or map `IllegalArgumentException` to 400) so the handler contract covers those paths.
- **Resolution:** Removed encoder `IllegalArgumentException` (#34); `DeviceLevelService` null level → `IllegalStateException` (post-validation, 500 per #47). No blanket JDK→400 mapping.
- **Agent/session:** D8-2026-09-24

### #37 [solved] [D8] InvalidSwitchActionException has no production throw site
- **Issue:** 37
- **Status:** solved
- **Severity:** nit
- **Where:** `manager.exception.model.InvalidSwitchActionException`
- **Finding:** Type is registered in `GlobalExceptionHandler` and used in a WebMvc test, but no production code throws it.
- **Why it matters:** Inflates the exception taxonomy with a dead leaf and suggests an unfinished or abandoned mapping path.
- **Suggestion:** Throw it from the live invalid-action path or remove it from the model/handler until needed.
- **Resolution:** Removed type, handler mapping, and WebMvc-only test; wire validation covers invalid actions.
- **Agent/session:** D8-2026-09-24

### #38 [solved] [D8] ErrorResponseDTO carries only a free-text message
- **Issue:** 38
- **Status:** solved
- **Severity:** nit
- **Where:** `manager.exception.shared.response.ErrorResponseDTO`
- **Finding:** Error body is `message` + `timestamp` with no stable code/type field, while several domain exception classes collapse to the same HTTP status.
- **Why it matters:** API clients cannot branch on error kind without parsing English messages that may change.
- **Suggestion:** Add a stable machine-readable error code (or exception simple name) alongside the message.
- **Resolution:** Added opaque API `code` (`validation_error`, `bad_request`, `invalid_category`, `invalid_command`, `unsupported_configuration`, `not_found`, `method_not_allowed`, `internal_error`); no Java type names on the wire.
- **Agent/session:** D8-2026-09-24

### #39 [solved] [D9] CommandResponse name is domain-flavored HTTP I/O
- **Issue:** 39
- **Status:** solved
- **Severity:** should-fix
- **Where:** `manager.infrastructure.http.CommandResponse`; `HttpExecutor`
- **Finding:** Shared HTTP result type is named `CommandResponse` (status/body only) even though infrastructure no longer owns control-domain types, so generic GET results read as “commands.”
- **Why it matters:** Higher layers import an infra type whose name implies control semantics and blurs reusable HTTP vs command-transport vocabulary.
- **Suggestion:** Rename to a neutral HTTP response type (e.g. status+body) at the infrastructure boundary.
- **Resolution:** Renamed to `HttpResponse` in `manager.infrastructure.http`; appliances `CommandResponseDTO` unchanged.
- **Agent/session:** D9-2026-09-24

### #40 [solved] [D9] Refresh depends on concrete AppTaskExecutor
- **Issue:** 40
- **Status:** solved
- **Severity:** should-fix
- **Where:** `manager.infrastructure.executor.AppTaskExecutor`; caller `GatewayRefreshGate`
- **Finding:** Infra exposes a concrete `@Component` subclass of `ThreadPoolTaskExecutor`; refresh injects `AppTaskExecutor` rather than `Executor` / `TaskExecutor`.
- **Why it matters:** Higher layers couple to the Spring pool implementation and infra bean type, weakening DIP and complicating substitute executors in tests.
- **Suggestion:** Publish a standard `Executor` (or `TaskExecutor`) bean and keep pool wiring inside infrastructure.
- **Resolution:** Introduced `AppExecutor` interface; `GatewayRefreshGate` injects `AppExecutor`; `AppTaskExecutor` remains the `@Component` implementation.
- **Agent/session:** D9-2026-09-24

### #41 [solved] [D9] AppTaskExecutor dual lifecycle initialization
- **Issue:** 41
- **Status:** solved
- **Severity:** nit
- **Where:** `AppTaskExecutor` constructor (`initialize()`) + `@PreDestroy destroyPool`
- **Finding:** Pool is configured and `initialize()`d in the constructor while the type is also a Spring-managed `ThreadPoolTaskExecutor` bean with manual `@PreDestroy` shutdown.
- **Why it matters:** Factory/lifecycle ownership is unclear (constructor vs container callbacks), which makes reuse and shutdown ordering harder to reason about.
- **Suggestion:** Prefer a `@Bean` factory (or single InitializingBean path) that configures, starts, and destroys the pool in one place.
- **Resolution:** Same `@Component` implements `InitializingBean` / `DisposableBean` for start/stop; no `@Configuration`/`@Bean` factory.
- **Agent/session:** D9-2026-09-24

### #42 [solved] [D9] HttpExecutor is GET-and-full-URL only
- **Issue:** 42
- **Status:** solved
- **Severity:** nit
- **Where:** `manager.infrastructure.http.HttpExecutor`; `RestHttpClient` (metrics description “Outbound HTTP calls to gateways”)
- **Finding:** The reusable HTTP port only offers `get(String url)`, and the Rest client’s metric text assumes gateway outbound calls—shaped by today’s MegaD GET-everything usage.
- **Why it matters:** A non-GET or non-gateway HTTP need either stretches this SPI awkwardly or forks a second client beside the “generic” executor.
- **Suggestion:** Keep MegaD URL assembly in gateway clients, but treat the infra port as general HTTP (method/headers as needed) and avoid gateway-specific wording in the shared client.
- **Resolution:** Metric description set to "Outbound HTTP requests"; `get(String url)` left as-is until a non-GET caller exists.
- **Agent/session:** D9-2026-09-24

### #43 [solved] [D10] Light wire DTO embeds control SwitchAction
- **Issue:** 43
- **Status:** solved
- **Severity:** should-fix
- **Where:** `manager.appliances.light.model.dto.LightCommandDTO`
- **Finding:** The appliances HTTP body type imports `manager.control.model.cmd.attributes.SwitchAction` as its `@NotNull` field, so the public lights JSON contract is owned by the control package rather than the category façade.
- **Why it matters:** `appliances` cannot evolve its wire vocabulary independently of control; the category API is only a thin path/category wrapper, not a real boundary around request shape.
- **Suggestion:** Own a lights (or appliances) wire action type and map it to `SwitchAction`/`SwitchCommand` at the controller edge.
- **Resolution:** Added appliances-owned `LightSwitchAction`; `LightCommandDTO` no longer imports control `SwitchAction`; mapper maps wire enum to `SwitchCommand`.
- **Agent/session:** D10-2026-09-24

### #44 [solved] [D10] SpaController enumerates exact client paths
- **Issue:** 44
- **Status:** solved
- **Severity:** should-fix
- **Where:** `manager.web.SpaController`
- **Finding:** SPA deep-link support is a fixed `@GetMapping` list (`/home`, `/home/`, `/home/admin`, `/home/admin/`) forwarding to `index.html`, mirrored to today’s React routes under basename `/home`.
- **Why it matters:** Each new client route requires a matching backend mapping or refresh/deep-link returns 404; the web entrypoint owns the SPA route table instead of a catch-all under `/home`.
- **Suggestion:** Prefer a single `/home/**` (API-excluding) forward-to-index rule so the backend does not track every client path.
- **Resolution:** SpaController uses `/home` catch-all patterns excluding `assets` and file extensions so client routes forward to index while static assets stay on the resource handler.
- **Agent/session:** D10-2026-09-24

### #45 [solved] [D10] Domain ops policy missing from config surface
- **Issue:** 45
- **Status:** solved
- **Severity:** should-fix
- **Where:** `application.properties` (vs `DeviceStateRefreshScheduler` cron; `GatewayRefreshGate` cooldown/backoff constants)
- **Finding:** Properties cover app name, logging, datasource, JPA, and actuators only; refresh schedule (`0 0 * * * *`) and gate SUCCESS_COOLDOWN / INITIAL_BACKOFF / MAX_BACKOFF live as code constants with no property overlay.
- **Why it matters:** Operators cannot tune refresh cadence or backoff without a rebuild, while the declared config surface implies those knobs do not exist.
- **Suggestion:** Expose schedule and gate timing via `application.properties` (or `@ConfigurationProperties`) and keep code as defaults only.
- **Resolution:** Exposed cron and gate cooldown/backoff via `application.properties` (`app.state.refresh.*`) injected with `@Value` / `@Scheduled(cron="${...}")` defaults matching prior constants.
- **Agent/session:** D10-2026-09-24

### #46 [solved] [D10] Generic CommandResponseDTO lives under light
- **Issue:** 46
- **Status:** solved
- **Severity:** nit
- **Where:** `manager.appliances.light.model.dto.CommandResponseDTO`
- **Finding:** A category-neutral command HTTP result DTO (`statusCode`/`body`) sits in the `light` package beside `LightCommandDTO`.
- **Why it matters:** The next appliance category either duplicates the same response shape or awkwardly depends on `appliances.light` for a shared wire type, weakening the `appliances.*` façade convention.
- **Suggestion:** Lift the shared response DTO to `appliances` (or a shared API dto package) and keep only light-specific request types under `light`.
- **Resolution:** Moved `CommandResponseDTO` to `manager.appliances.model.dto`; light keeps request DTOs only.
- **Agent/session:** D10-2026-09-24

### #47 [solved] [D8] Exception throw-site layering and unification
- **Issue:** 47
- **Status:** solved
- **Severity:** should-fix
- **Where:** `manager.exception.model/**`; throw sites in `control`, `device`, `gateway` (dispatchers/validators/services/encoders); `GlobalExceptionHandler` stays thin
- **Finding:** Domain failures are a flat set of sibling `RuntimeException`s plus leftover JDK `IllegalArgumentException`, with no shared contract for which layer may throw which type. `GlobalExceptionHandler` as a single advice map is fine; the gap is throw-site responsibility and a unified domain exception family.
- **Why it matters:** Callers and the HTTP edge cannot rely on a stable taxonomy (config vs client input vs not-found vs assume-valid breach), so related symptoms surface as #34–#38 without a single ownership story.
- **Suggestion:** Keep `GlobalExceptionHandler`. Unify domain exceptions (shared base or sealed hierarchy) and enforce throw-site layers: API/capability/command-shape → `Invalid*` / `UnsupportedCommand*`; wiring/registry gaps → `UnsupportedConfiguration*`; aggregate lookup → `ResourceNotFound*`; post-validation internals → no client-facing throws (`IllegalStateException` → 500). Retire or wire dead types; ban raw `IllegalArgumentException` at service boundaries. Treat #34–#38 as follow-ons of this contract.
- **Resolution:** Added `DomainException` base; live domain types extend it; documented throw-site contract; #34–#38 follow that contract. `GlobalExceptionHandler` stays thin.
- **Agent/session:** D8-2026-09-26
