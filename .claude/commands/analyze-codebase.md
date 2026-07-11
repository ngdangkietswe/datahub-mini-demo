# Skill: analyze-codebase

Scan the entire project codebase and produce two structured documents:
- `docs/architecture/codebase-spec.md` — complete technical overview
- `docs/architecture/data-model.md` — all entities, relationships, and DB schema

---

## Step 1 — Detect Project Type

Before scanning, identify the project type by checking for these files (in order):

| File present | Project type | Language |
|---|---|---|
| `pom.xml` | java-maven | Java |
| `build.gradle` / `build.gradle.kts` | java-gradle | Java/Kotlin |
| `go.mod` | golang | Go |
| `package.json` | nodejs | TypeScript/JavaScript |
| `pyproject.toml` / `requirements.txt` | python | Python |

Then apply the **language-specific scan strategy** below that matches the detected type.

---

## Step 2 — Language-Specific Scan Strategy

### 🟦 Java / Spring Boot (Maven or Gradle)

Scan focus:
- `*Controller.java` — REST endpoints, request mapping
- `I*UseCase.java` / `*UseCase.java` — business logic interfaces & implementations
- `I*Repository.java` — repository ports
- `Jpa*.java` / `*Repository.java` (JPA adapter) — DB adapter
- `*Request.java` / `*Response.java` / `*Resource.java` / `*Dto.java` — DTOs
- `Enum*.java` — enumerations
- `*Exception.java` / `*ErrorCode.java` / `*BusinessError.java` — error handling
- `*Config.java` / `*Filter.java` / `*Interceptor.java` — cross-cutting
- `*Mapper.java` (MapStruct) — object mapping
- `*Scheduler.java` / `*Job.java` — scheduled tasks
- `*EventListener.java` / `*EventPublisher.java` — event handling
- `src/main/resources/db/migration/` — Flyway/Liquibase migrations

Architecture patterns to detect:
- Layer dirs: `application/`, `domain/`, `infrastructure/` → Hexagonal
- Layer dirs: `controller/`, `service/`, `repository/` → Layered MVC
- Naming: `I{Domain}UseCase` → Clean/Hexagonal convention

Extract and document:
- Base REST path, versioning strategy, response wrapper type
- Entity base class (auditing fields like `created_at`, `created_by`)
- Error handling pattern (`@ControllerAdvice`, custom exception hierarchy)
- Auth mechanism (JWT, Spring Security config)
- Bean validation approach (`@Valid`, `@Validated`)
- Mapping strategy (MapStruct mappers)
- Caching strategy (Redis, `@Cacheable`)
- Kafka producers/consumers if present

---

### 🟩 Go

Scan focus:
- `cmd/*/main.go` — entrypoints (one per service/binary)
- `internal/handler/` or `internal/*/handler/` — HTTP/gRPC handlers
- `internal/usecase/` or `internal/*/usecase/` — business logic
- `internal/repository/` or `internal/*/repository/` — data access interfaces & implementations
- `internal/*/model/` or `internal/*/entity/` — domain models
- `pkg/` — shared/reusable packages
- `internal/*/dto/` or `internal/*/request/` / `internal/*/response/` — DTOs
- `proto/` — Protobuf definitions (.proto files)
- `pb/` or `gen/` — generated gRPC/protobuf code (note: document interface/service definition only, NOT generated internals)
- `internal/*/wire.go` or `wire_gen.go` — dependency injection via Wire
- `internal/*/fx.go` or `*module.go` or `*fx_module.go` — Uber FX module declarations
- `migration/` or `db/migration/` — SQL migration files
- `*.go` files with `var _ Interface = (*Impl)(nil)` — interface compliance checks (list all)

Framework-specific extras:

**Fiber** (`github.com/gofiber/fiber`):
- Look for `fiber.New()`, `app.Get/Post/Put/Delete/Patch`, `app.Use()` (middleware)
- Document all route groups (`app.Group(...)`) and their prefix
- Note `fiber.Ctx` usage patterns (JSON parse, headers, locals)
- Look for custom error handler in `fiber.Config{ErrorHandler: ...}`

**Gin** (`github.com/gin-gonic/gin`):
- Look for `gin.New()` / `gin.Default()`, `router.Group(...)`, `gin.Context`
- Document middleware via `router.Use(...)`

**Echo** (`github.com/labstack/echo`):
- Look for `echo.New()`, `e.GET/POST`, `echo.Context`, `e.Use()`

**gRPC** (`google.golang.org/grpc`):
- Look for `pb.Unimplemented*Server` — list all gRPC service implementations
- Document all `.proto` service definitions: service name, RPCs (method, request type, response type, unary/stream)
- Look for `grpc.NewServer(...)` with interceptors (auth, logging, recovery, tracing)
- Note `grpc.Dial` / `grpc.NewClient` for downstream gRPC calls

**Uber FX** (`go.uber.org/fx`):
- Look for `fx.Module(...)` — list all modules and what they provide
- Look for `fx.New(...)` in `main.go` — document the full dependency graph wiring
- Look for `fx.Provide(...)` and `fx.Invoke(...)` — list all providers and invokers

**Wire** (`github.com/google/wire`):
- Look for `//go:build wireinject` and `wire.Build(...)` — document injector functions

**EntGo** (`entgo.io/ent`):
- Look for `ent/schema/*.go` — these ARE the entity definitions; document every schema struct
- Extract: Fields (name, type, optional/required, default, validators), Edges (relation name, type, direction, target entity), Indexes, Annotations
- Look for `ent.Client` usage in repositories — note query patterns used

**GORM** (`gorm.io/gorm`):
- Look for structs embedding `gorm.Model` or tagged with `gorm:"..."` — these are entities
- Document all `db.Find/First/Create/Save/Delete` call patterns

**sqlx / pgx / database/sql**:
- Look for raw SQL strings — document table names and query patterns found
- Note any `sqlx.NamedExec`, `pgx.Query`, `sql.Prepare` patterns

**Redis** (`github.com/redis/go-redis`):
- Document all `rdb.Get/Set/Del/HGet/HSet/Expire/Publish/Subscribe` call sites
- Note key naming patterns and TTL values used
- Identify if used for: caching, pub/sub, rate limiting, session, distributed lock

**Firebase** (`firebase.google.com/go`):
- Document which Firebase services are used: Auth, Firestore, Storage, FCM, RTDB
- Note auth token verification pattern (`auth.VerifyIDToken`)
- Note Firestore collection names and document patterns if present

**Cron / Scheduler** (`github.com/robfig/cron`):
- List all registered cron jobs: schedule expression, function/handler name, description if commented

**Viper** (`github.com/spf13/viper`):
- Document all config keys read (`viper.GetString`, `viper.GetInt`, etc.)
- Note config file name/path and env var binding

**Zap** (`go.uber.org/zap`):
- Note logger initialization pattern (production vs development)
- Note if logger is passed via context or as struct field

Extract and document (Go — general):
- Context propagation: confirm `context.Context` as first param across handlers → usecase → repository chain
- Error wrapping convention: `fmt.Errorf("...: %w", err)` vs custom error types vs sentinel errors
- Interface definition location (same package as implementation, or separate port package?)
- Test patterns: table-driven (`t.Run`), mock library (`testify/mock`, `gomock`), test file co-location
- Middleware chain order (auth → logging → recovery → tracing)

---

### 🟨 Node.js / TypeScript (NestJS, Express, Fastify, Next.js)

Scan focus:
- `*.controller.ts` — route handlers, endpoint decorators
- `*.service.ts` — business logic
- `*.repository.ts` / `*.dao.ts` — data access
- `*.module.ts` — NestJS module declarations (imports, providers, exports)
- `*.dto.ts` — request/response DTOs (class-validator decorators)
- `*.entity.ts` / `*.model.ts` — ORM entities (TypeORM, Prisma)
- `*.guard.ts` / `*.middleware.ts` / `*.interceptor.ts` / `*.filter.ts` — cross-cutting
- `*.spec.ts` / `*.test.ts` — test files
- `prisma/schema.prisma` — Prisma schema (treat as authoritative data model)
- `src/migrations/` or `db/migrations/` — TypeORM / Knex migrations

Framework-specific extras:

**NestJS**:
- Document full module hierarchy (which module imports which)
- List all `@Controller` with their route prefix and methods
- List all `@Injectable` services and their injected dependencies
- Note `@UseGuards`, `@UseInterceptors`, `@UsePipes` decorators
- Note global middleware/pipes/guards registered in `main.ts`

**Express / Fastify**:
- Document router structure: file → route prefix → methods
- Document middleware stack registration order

**Next.js**:
- Document API routes under `pages/api/` or `app/api/`
- Note route handlers (GET, POST, etc.) and middleware (`middleware.ts`)

Extract and document:
- DI pattern (NestJS decorators vs manual factory pattern)
- Validation library (`class-validator` + `class-transformer`, `zod`, `joi`)
- ORM/query builder: TypeORM entities and relations, Prisma models, Knex, Drizzle
- Auth strategy: JWT guard, Passport strategies (`@nestjs/passport`), session
- Error handling: global exception filter, custom error class hierarchy
- API versioning (`@nestjs/versioning`, URL prefix, header)
- Event/queue: BullMQ, `@nestjs/bull`, `EventEmitter2`

---

### 🟥 Python (FastAPI, Django, Flask)

Scan focus:
- `*router.py` / `*views.py` / `*endpoints.py` — route handlers
- `*service.py` / `*use_case.py` — business logic
- `*repository.py` / `*dao.py` — data access
- `*schema.py` / `*dto.py` — Pydantic models (request/response)
- `*model.py` — ORM models (SQLAlchemy, Django ORM, Tortoise)
- `*middleware.py` / `*dependency.py` — cross-cutting
- `alembic/versions/` or `*/migrations/` — DB migrations
- `*test*.py` / `test_*.py` — test files
- `celery.py` / `*tasks.py` — async task definitions

Framework-specific extras:

**FastAPI**:
- List all `APIRouter` instances, their prefix and tags
- Document all route functions: method, path, `Depends()` chain, response model
- Note `lifespan` / `startup` / `shutdown` events

**Django**:
- Document `urls.py` route patterns per app
- Note DRF `ViewSet` / `APIView` classes and their serializers

Extract and document:
- Dependency injection: `Depends()` chain depth, shared dependencies (DB session, auth user)
- Pydantic version (v1 vs v2) and model patterns
- ORM: SQLAlchemy core vs ORM, async (`asyncpg`) vs sync
- Auth: OAuth2 password flow, JWT (`python-jose`), Django Auth
- Async: which routes/services are `async def`, background tasks (`BackgroundTasks`, Celery)
- Caching: Redis (`aioredis`, `redis-py`), `functools.lru_cache`

---

## Step 3 — Write Output Documents

### `docs/architecture/codebase-spec.md`

Use this structure (adapt section headings to project type — e.g., "Handlers" instead of "Controllers" for Go):

```
# Codebase Specification — {PROJECT_NAME}
> Generated by /analyze-codebase | Date: {DATE}

## 1. Project & Stack
(table: Language, Version, Framework, Build Tool, Architecture Style, Key Libraries with versions)

## 2. Architecture
- Style: {Hexagonal | Go Standard Layout | Layered MVC | Clean Architecture | etc.}
- Directory structure overview (tree, 2-3 levels)
- Layer descriptions and boundaries
- Dependency flow (ASCII diagram: which layer calls which)

## 3. Conventions
- Naming conventions (table: Component | Pattern | Example)
- REST/gRPC API conventions (base path, versioning, response envelope, auth header)
- Error handling pattern (error types, wrapping, HTTP status mapping)
- Logging pattern (library, log levels, fields always included)
- Config pattern (source, key naming, env var override)

## 4. Cross-Cutting Concerns
- Authentication & Authorization (mechanism, token type, enforcement point)
- Middleware / Interceptors (list in execution order)
- Caching (backend, key patterns, TTL conventions)
- Async / Event-driven (queue/broker, topics/queues, producer/consumer locations)
- Observability (tracing library, metrics, log aggregation)

## 5. Modules & APIs
(Repeat per domain/module:)
### {Domain Name}
- Handler/Controller: {file path}
- Use Case/Service: {file path}
- Repository: {file path}
- Endpoints table:
  | Method | Path | Auth | Description |
  |--------|------|------|-------------|

## 6. Business Contexts
(Per domain: what the domain does, key business rules inferred from code)

## 7. Third-Party Integrations
(table: Service | SDK/Library | Usage | Integration Point)

## 8. Infrastructure
- Docker: Dockerfile strategy, docker-compose environments
- CI/CD: pipeline file location, stages
- DB Migration: tool, file location, current state
- Scheduler/Cron: jobs list with schedule

## 9. Test Coverage Pattern
- Test framework
- Test file location convention
- Mocking approach
- Coverage of: unit / integration / e2e

## 10. Analysis Notes
- Inconsistencies found (naming deviations, mixed patterns)
- TODOs / FIXMEs found (list with file:line)
- Dead code or unused files observed
- Missing test coverage areas
- Recommendations (optional)
```

---

### `docs/architecture/data-model.md`

```
# Data Model — {PROJECT_NAME}
> Generated by /analyze-codebase | Date: {DATE}

## Entities
(Repeat per entity:)
### {EntityName}
| Field | Type | Nullable | Default | Constraints | Description |
|-------|------|----------|---------|-------------|-------------|

## Relationships
(ASCII ER diagram or text description:)
{EntityA} 1──* {EntityB} via {edge/FK name}
{EntityC} *──* {EntityD} via {join table}

## Enums / Constants
(Repeat per enum:)
### {EnumName}
| Value | Description |
|-------|-------------|

## DB Migration History
| File | Description |
|------|-------------|

## Supporting / System Tables
(e.g., ShedLock, outbox, audit_log — if found)
```

---

## Output Rules

- Be exhaustive — every handler/controller/service/repository/entity found must appear in the output
- For Go: document interface definitions separately from their implementations
- For generated code (protobuf `.pb.go`, EntGo `ent/`, Wire `wire_gen.go`): document the **schema/interface definition** only, not the generated internals
- Use tables for structured data, code blocks for method signatures and patterns
- Cross-reference: every endpoint in Section 5 should map to a handler file that exists
- Note anything that deviates from the conventions you detected
- If a TODO/FIXME is relevant to architecture understanding, call it out in Section 10
- Do NOT invent fields, endpoints, relationships, or business rules not found in code
- If something is ambiguous (e.g., a field purpose is unclear), note it as "purpose unclear — verify" rather than guessing

## Output Files
- `docs/architecture/codebase-spec.md`
- `docs/architecture/data-model.md`
