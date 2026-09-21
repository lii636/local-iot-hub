# Agent review prompt — `src/` only

You are reviewing this backend. **Read-only:** do not edit production or test code, config, or Gradle. The only file you may write is [`AGENT_REVIEW_NOTES.md`](AGENT_REVIEW_NOTES.md) (append findings).

## Hard rules for every agent

1. **One pass ID per session.** Do not combine passes. If the user did not name a pass, ask which ID (e.g. `D3`, `F4`) before exploring.
2. **Stay inside that pass’s “Allowed paths”.** Do not wander into other packages “for context” beyond a skim of call sites listed under **May glance at**.
3. **No code changes.** Notes only in `AGENT_REVIEW_NOTES.md`.
4. **Number every finding** with the next global `#N` (see Issue numbering below).
5. **Status every finding** (see Issue status below). New findings are **`open`**.
6. **No speculative rewrites.** One-sentence suggestion max; do not implement.
7. **Do not re-review** findings already logged for the same pass ID unless the user asks for a re-pass.
8. **Ignore** formatting/import/checkstyle unless the user adds that as an explicit pass.

### Before you start

1. Read this file’s section for your pass ID only.
2. Skim [`AGENT_REVIEW_NOTES.md`](AGENT_REVIEW_NOTES.md) for existing entries with that pass ID.
3. Explore only allowed paths; append findings; stop.

### Issue numbering (required)

Every finding **must** get a global sequential issue number shared across all passes.

1. Open `AGENT_REVIEW_NOTES.md` and find the highest `#N` already used in Log headings (`### #N [...]`).
2. Assign the next integers in order for each new finding in this session (`highest + 1`, then `+ 2`, …).
3. Never reuse, renumber, or delete prior issue numbers. Append only.
4. If the Log has no numbered issues yet, start at `#1`.
5. Put the number in the heading **and** in the `Issue` field (same value).

### Issue status (required)

Every finding **must** show status in **both** the heading and the `Status` field (same value).

| Status | Meaning |
|--------|---------|
| `open` | Not fixed yet (default for new findings) |
| `solved` | Fixed / intentionally resolved |

Heading form (status must be scannable in the Log):

`### #<N> [STATUS] [PASS-ID] <short title>`

Examples: `### #15 [open] [D5] Gate and worker share mutable state` · `### #1 [solved] [D1] …`

- Review agents **append** with `[open]` / `Status: open` only.
- Do **not** renumber or delete entries when status changes. Who fixes the code (or the human) updates the heading token and `Status` field; optional `Resolution:` one-liner when marking `solved`.

### Note template

```markdown
### #<N> [open] [<PASS-ID>] <short title>
- **Issue:** <N>
- **Status:** open
- **Severity:** blocker | should-fix | nit
- **Where:** `path/or/Type` (optional line/range)
- **Finding:** <what>
- **Why it matters:** <design or behavior impact>
- **Suggestion:** <one sentence; no patch>
- **Agent/session:** <optional id or date>
```

When solved (edit in place; keep `#N`):

```markdown
### #<N> [solved] [<PASS-ID>] <short title>
- **Issue:** <N>
- **Status:** solved
- …
- **Resolution:** <one sentence what changed>
```

- **blocker** — should block calling this area done / release confidence  
- **should-fix** — clear smell or gap  
- **nit** — optional polish / open question  

---

# Track D — Design quality (`src/main`)

**Goal:** cleanliness, coupling, cohesion, SOLID, naming, duplication, boundaries.  
**Not the goal:** correctness (Track F). Flag function only if the issue is structural (dead package, duplicate live trees, unreachable type).

Recommended order: `D1` → `D2` → … → `D10`. Run **one** ID per agent.

---

## D1 — Top-level package map

| | |
|--|--|
| **Allowed paths** | Package directories under `src/main/java/manager/` (structure + a light skim of public types). Do **not** deep-read every class. |
| **May glance at** | `ManagerApplication.java`, `src/main/resources/application.properties` |
| **Do not review** | Method bodies, tests, protocol details |

**Focus**

- Does each top-level package (`gateway`, `device`, `state`, `control`, `infrastructure`, `exception`, `appliances`, `web`) have a clear ownership story?
- Obvious misplaced types at package root?
- Dependency direction between packages (who should depend on whom)?

**Done when** you have noted boundary smells only at package level (or explicitly “no issues”).

---

## D2 — Gateway CRUD surface

| | |
|--|--|
| **Allowed paths** | `manager/gateway/controller/**`, `manager/gateway/service/**`, `manager/gateway/repository/**`, `manager/gateway/model/**` |
| **May glance at** | Exception types thrown from these services |
| **Do not review** | `gateway/client/**`, device, control, refresh |

**Focus**

- Controller thinness; service vs repository responsibilities (SRP)
- Entity/DTO/mapper leakage across layers
- Naming and public API of `GatewayService` / DTOs
- Coupling from gateway CRUD into unrelated domains

**Done when** gateway HTTP+persistence design is covered; clients are out of scope.

---

## D3 — Gateway clients & status readers

| | |
|--|--|
| **Allowed paths** | `manager/gateway/client/**` |
| **May glance at** | `manager/infrastructure/http/**` (interfaces used, not full review) |
| **Do not review** | Gateway CRUD (D2), control encoders, full infrastructure pass (D9) |

**Focus**

- `GatewayClient` / dispatcher / MegaD client: OCP (new protocol = new class?)
- Status reader + dispatcher + parser split: cohesion vs leaky MegaD details
- DIP: do callers depend on abstractions?
- Hardcoding vs `EncoderKey`-style keys if present

**Done when** client/status design is covered without redesigning CRUD or HTTP stack.

---

## D4 — Device CRUD surface

| | |
|--|--|
| **Allowed paths** | `manager/device/controller/**`, `manager/device/service/**`, `manager/device/repository/**`, `manager/device/model/**` |
| **May glance at** | Gateway model types referenced by device entities/DTOs |
| **Do not review** | `manager/state/**`, control |

**Focus**

- Same as D2 for devices + device levels
- Cross-aggregate coupling (device ↔ gateway) — acceptable or too tight?
- Mapper/DTO consistency with gateway patterns

**Done when** device persistence API design is covered; refresh/state deferred to D5.

---

## D5 — Device state refresh

| | |
|--|--|
| **Allowed paths** | `manager/state/**` |
| **May glance at** | Types they call in `gateway/client/status/**`, `infrastructure/executor/**`, `device/**` |
| **Do not review** | Full gateway client design (D3), device CRUD (D4) |

**Focus**

- Gate / worker / scheduler / applier / service responsibilities (SRP, coupling)
- Package boundary vs `device` (state sync vs device CRUD)
- Who owns “refresh orchestration”?

**Done when** refresh architecture questions are logged; do not deep-dive MegaD parsers.

---

## D6 — Control: command models & service orchestration

| | |
|--|--|
| **Allowed paths** | `manager/control/model/**`, `manager/control/service/**` (including `component/validation/**`) |
| **May glance at** | Encoder dispatcher interface (names only), `DeviceControlService` call-outs |
| **Do not review** | Encoder implementations (D7), gateway clients (D3) |

**Focus**

- Command model cohesion; mapper placement
- Validation pipeline: dispatcher vs validators; OCP for new device/protocol
- `DeviceControlService` orchestration vs knowing too much about encoding/transport
- Coupling from control → device/gateway packages

**Done when** validate+orchestrate design is covered; payload encoding left to D7.

---

## D7 — Control: encoders & payloads

| | |
|--|--|
| **Allowed paths** | `manager/control/encoder/**` |
| **May glance at** | Command types in `control/model/cmd/**` (inputs only) |
| **Do not review** | Validation (D6), gateway HTTP clients (D3) |

**Focus**

- Dispatcher + key + MegaD light encoders: OCP / DIP
- Payload types: clear boundary vs leaking HTTP/query concerns
- Fat interfaces or protocol bleed into generic encoder API

**Done when** encoding extension points are assessed.

---

## D8 — Exceptions & error API

| | |
|--|--|
| **Allowed paths** | `manager/exception/**` |
| **May glance at** | Throw sites only enough to see mapping coverage (do not redesign callers) |
| **Do not review** | Business logic in services |

**Focus**

- Exception type taxonomy (granularity, naming)
- `GlobalExceptionHandler` cohesion; consistent `ErrorResponseDTO`
- Whether domain exceptions leak infrastructure concerns

**Done when** cross-cutting error shape is reviewed once.

---

## D9 — Infrastructure

| | |
|--|--|
| **Allowed paths** | `manager/infrastructure/**` |
| **May glance at** | Callers in gateway client / refresh (dependency direction only) |
| **Do not review** | Protocol parsers, business services |

**Focus**

- HTTP executor/client abstractions: reusable vs MegaD-specific
- `AppTaskExecutor` (or similar): factory/lifecycle clarity, coupling to domain
- DIP for higher layers

**Done when** infra seams are assessed in isolation.

---

## D10 — Thin entrypoints & config

| | |
|--|--|
| **Allowed paths** | `manager/appliances/**`, `manager/web/**`, `ManagerApplication.java`, `src/main/resources/application.properties` |
| **May glance at** | Services/controllers they delegate to |
| **Do not review** | Deep device/control implementation |

**Focus**

- Is `appliances` a justified façade convention for category command APIs?
- SPA controller responsibilities
- Config surface: domain knowledge in properties vs code

**Done when** edge packages are assessed without redoing D2–D7.

---

# Track F — Functionality / behavior (`src/main` + matching `src/test`)

**Goal:** behavior vs tests; coverage gaps; main/test drift.  
**Not the goal:** SOLID/style (Track D). Mention design only if it blocks verifying behavior.

For each pass: read **production** under Allowed paths **and** the **matching test tree** (mirror package under `src/test/java`).  
Recommended order: `F1` → `F2` → … → `F8`. **One** ID per agent.

---

## F1 — Gateway CRUD behavior

| | |
|--|--|
| **Allowed paths** | `src/main/java/manager/gateway/controller/**`, `.../service/**`, `.../repository/**`, `.../model/**` + matching `src/test/java/manager/gateway/**` (exclude `client` tests) |
| **Do not review** | `gateway/client/**` (F2), design-only nits |

**Focus**

- CRUD happy/failure paths vs tests
- Exception/status contract vs handler expectations
- Gaps: main behavior without tests; tests for removed behavior

---

## F2 — Gateway client & status read behavior

| | |
|--|--|
| **Allowed paths** | `src/main/java/manager/gateway/client/**` + matching tests under `src/test/java/manager/gateway/client/**` |
| **May glance at** | `infrastructure/http` tests only if client tests depend on them |
| **Do not review** | CRUD (F1), control send path (F4) |

**Focus**

- Client dispatch, MegaD calls, status parse/read behavior vs tests
- Failure/timeout handling as tested
- Parser edge cases covered or missing

---

## F3 — Device & device-level CRUD behavior

| | |
|--|--|
| **Allowed paths** | Device controller/service/repository/model under `src/main/.../device/` **excluding** `refresh` and `state` + matching tests under `device/controller`, `device/service` (not refresh/state) |
| **Do not review** | Refresh (F5), control (F4) |

**Focus**

- Device/level CRUD vs tests; multi-entity update behavior if present
- Error paths and API contract

---

## F4 — Command path behavior

| | |
|--|--|
| **Allowed paths** | `src/main/java/manager/control/**` + `src/test/java/manager/control/**` |
| **May glance at** | Gateway client interfaces used when sending |
| **Do not review** | Refresh scheduling (F5), gateway CRUD (F1) |

**Focus**

- Validate → encode → send flow vs tests
- Unsupported command/config paths
- Appliances controller integration tests under `appliances` only if they assert control behavior — prefer `F7` for appliances-only

---

## F5 — State refresh behavior

| | |
|--|--|
| **Allowed paths** | `src/main/java/manager/state/**` + matching tests under `src/test/java/manager/state/**` |
| **May glance at** | Status reader types used by workers |
| **Do not review** | Encoder design, gateway CRUD |

**Focus**

- Scheduler / gate / worker / applier behavior vs tests
- Concurrency assumptions covered by tests

---

## F6 — Infrastructure HTTP / executor behavior

| | |
|--|--|
| **Allowed paths** | `src/main/java/manager/infrastructure/**` + `src/test/java/manager/infrastructure/**` |
| **Do not review** | Callers’ business logic |

**Focus**

- HTTP client/executor behavior vs unit tests
- Gaps in error/retry/timeout coverage if claimed by code

---

## F7 — Appliances & web entrypoints

| | |
|--|--|
| **Allowed paths** | `src/main/java/manager/appliances/**`, `manager/web/**` + `src/test/java/manager/appliances/**` (and web tests if any) |
| **Do not review** | Full control stack (F4) beyond what appliance tests assert |

**Focus**

- Appliances (e.g. lights) API behavior vs tests
- SPA routing assumptions (smoke only)

---

## F8 — Exception mapping behavior

| | |
|--|--|
| **Allowed paths** | `src/main/java/manager/exception/**` + any tests that assert HTTP error bodies/status (search test tree for handler/error DTO usage) |
| **May glance at** | Throw sites to list mapped vs unmapped exceptions |
| **Do not review** | Redesign of domain services |

**Focus**

- Each exception type → status/body as tested or implied
- Unmapped exceptions / inconsistent responses

---

# Pass index (for humans assigning work)

| ID | Track | Topic |
|----|--------|--------|
| D1 | Design | Top-level package map |
| D2 | Design | Gateway CRUD surface |
| D3 | Design | Gateway clients & status |
| D4 | Design | Device CRUD surface |
| D5 | Design | Device state refresh trees |
| D6 | Design | Control models & validation/orchestration |
| D7 | Design | Control encoders |
| D8 | Design | Exceptions |
| D9 | Design | Infrastructure |
| D10 | Design | Appliances, web, config |
| F1 | Function | Gateway CRUD |
| F2 | Function | Gateway clients & status |
| F3 | Function | Device CRUD |
| F4 | Function | Command path |
| F5 | Function | State refresh |
| F6 | Function | Infrastructure |
| F7 | Function | Appliances & web |
| F8 | Function | Exception mapping |

**User prompt example:** `Run review pass D5 only. Follow src/AGENT_REVIEW_PROMPT.md. Append to src/AGENT_REVIEW_NOTES.md.`
