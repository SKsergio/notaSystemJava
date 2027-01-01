# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

Spring Boot 4.0.5 / Java 21 REST backend for a **multi-tenant** school grades system (several schools on one install, isolated by a `tenant_id` column). Backend only; the frontend (Vue, on `localhost:3000` / `127.0.0.1:5173` per CORS) lives elsewhere. Code identifiers, comments, error messages and docs are in Spanish. Keep new user-facing messages in Spanish.

## Commands

Use the Maven wrapper; JDK 21 is required.

```bash
./mvnw spring-boot:run                    # run the app (http://localhost:8080, Swagger at /swagger-ui.html)
./mvnw clean package                      # build target/notas-0.0.1-SNAPSHOT.jar (runs tests)
./mvnw clean package -DskipTests          # build without tests
./mvnw compile                            # quick check; also regenerates MapStruct impls
./mvnw test                               # run tests
./mvnw test -Dtest=NotasApplicationTests  # single test class (append #method for one method)
```

There is no linter configured. The only test is a `@SpringBootTest` context-load test, so it needs a reachable PostgreSQL.

**Database:** PostgreSQL 16. `docker compose up -d --build` starts both the `db` (Postgres, database `sirio_system`, volume `pgdata`) and `app` (multi-stage `Dockerfile`, built with `-DskipTests`, photos in volume `uploads`) services; the container creates the database and Flyway creates the tables. Without Docker, create the database once with `CREATE DATABASE sirio_system;` (or run only `docker compose up -d db`). The schema is managed by Flyway (`src/main/resources/db/migration`): every entity change that affects tables needs a new `V<n>__*.sql`, and applied migrations are never edited. `V1` is the baseline (skipped on databases that predate Flyway). `ddl-auto` comes from `DDL_AUTO` (default `validate`); keep it on `validate`. Config is read from env vars, and `application.properties` also imports a root `.env` file (copy `.env.example`; `.env` is gitignored). `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET` (must be ≥32 chars or startup fails), `ADMIN_EMAIL` and `ADMIN_PASSWORD` have **no defaults**; optional ones are `DDL_AUTO`, `SHOW_SQL`, `PHOTO_DIR`, `JWT_EXPIRATION_MS`, `JWT_ISSUER`. In Docker, compose overrides `DB_URL` to use host `db` instead of `localhost`. On startup, `config/seeders/DatabaseSeeder` runs, in this order: tenant seeder, then roles and permissions, then the bootstrap superadmin (`ADMIN_EMAIL` / `ADMIN_PASSWORD`).

Uniqueness on soft-deletable tables is enforced with Postgres partial unique indexes (`uk_*_active ... WHERE active`), defined only in the Flyway migrations because JPA cannot express them, so deleted rows don't block re-creating them. `GlobalExceptionHandler` matches those index names to choose the error message. `@SQLDelete`/`@SQLRestriction` must use `true`/`false`, not `1`/`0`, because Postgres booleans are strict.

## Architecture

Base package: `com.sistema.notas`. It uses a classic layered layout. Each layer is split into `catalogues` (simple lookup entities: Degree, Section, Subject, Period), `core` (the academic domain) and `security`/`config`:

`controller` → `service` (interface) + `service/.../impl` → `respository` (note the misspelling, used throughout) → `entity`. DTOs live in `dto` and are mostly Java `record`s. Mapping goes through MapStruct (`mapper`), and dynamic filtering through JPA `Specification`s (`specifications`).

### Multi-tenancy (the most important cross-cutting concern)
- Tenant-scoped entities extend `entity/AuditableEntity`, which carries Hibernate `@TenantId tenantId`. Hibernate then **automatically filters every query and stamps every insert** with the current tenant, so never add manual `tenantId` filters or set it by hand. Global (non-tenant) entities such as `User`, `Role`, `Permission`, `UserTenantAccess` and `Tenant` extend `GlobalAuditableEntity` instead (id, `createdAt`, `updatedAt`, `active`). Catalogues extend `AbstractCatalogo` (name, unique code).
- How the tenant gets resolved: `JwtAuthenticationFilter` parses the bearer token (claims `uid`, `tenantId`, `role`, `superAdmin`, `permissions`) into `CustomUserDetails` **without hitting the DB**. `config/core/TenantFilter` then copies `tenantId` into the `TenantContext` ThreadLocal, and `config/core/TenantIdentifierResolver` (wired via `hibernate.tenant_identifier_resolver` in properties) hands it to Hibernate. With no context (seeders, public routes) it falls back to `-1`. The tenant always comes from the JWT, never from a client header.
- Public routes skip the tenant filter: `/api/auth/**`, `/photos/**`, swagger, and `/api/core/tenants` (global tenant management, `SUPERADMIN` only). If you add a route that is global or public, update both `TenantFilter.isPublicRoute` and `SecurityConfig`.

### Security / RBAC
- Stateless JWT with jjwt 0.12.6 and BCrypt(12). `User` is the global login identity (unique email). `UserTenantAccess` is the 3-way pivot of user + tenant + role, plus `institutionalPersonId` pointing at the Teacher/Manager/Student row in that tenant and per-user granted/revoked permission overrides. Effective permissions are computed at login (`AuthService`) and embedded in the token. A login issues the token for one membership (a "perfil": tenant + role): `User.lastAccessId` if it is still active, otherwise the oldest one. The response carries `currentAccess` and every membership in `accesses`. `POST /api/auth/switch-tenant` takes an `accessId`, issues a new token and stores it as `lastAccessId`.
- Authorities are `ROLE_<role>`, `ROLE_SUPERADMIN`, and raw permission strings named `module:action` (e.g. `student:write`). Endpoint restriction uses `@PreAuthorize` (method security is enabled). Most endpoints only require authentication.
- `InstitutionalPerson` (table `people`) is the person **inside one tenant**; a person is never shared across tenants. `Teacher`/`Manager`/`Student` are profiles (composition, not inheritance): they extend `entity/PersonProfile`, have their own id and point to the person via `person_id`, with at most one active profile of each type per person (partial unique index on `person_id` `WHERE active`). Profiles expose read-only getters that delegate to the person; personal data is written only through `PersonService` (`resolveForNewProfile` with an optional `personId` to reuse an existing person, `updatePersonData`, which changes it for every profile). The backend never merges people on its own: the frontend finds them with `GET /api/core/people/search?dui=&email=` and sends `personId`. Email and DUI are unique per tenant at the application level. `UserProvisioningService` creates or reuses the global `User` and adds a `UserTenantAccess` row, so one person can belong to several schools with a single login.

### Conventions seen across modules
- Controllers follow the same CRUD shape: `POST`; `GET` paginated with `page`, `size`, `search`, `fromDate`, `toDate`, returning `PaginateResponse<T>` via `PageMapper.toPaginateResponse(page, mapper::toResponseDTO)`; `GET all` for select lists (simple DTOs); `GET /{id}` (full DTO); `GET /edit/{id}` (edit DTO with FK ids); `PATCH /{id}` for update; `PATCH status/{id}` with `StatusUpdateRequestDTO`; `DELETE /{id}`.
- Listings (paginated and `GET all`) are ordered with `utils/DefaultSort`: `createdAt` ascending (oldest first), with `id` as tiebreaker. Use `DefaultSort.page(page, size)` and `findAll(..., DefaultSort.CREATION_ASC)`. Only lists with a domain order (periods by `startDate`, scheme items and curriculum by `sortOrder`, study plans by `effectiveFrom`) deviate.
- Services look up related entities by id and throw `ResourceNotFoundException` / `BadRequestException` (handled in `exceptions/GlobalExceptionHandler`), then set the relations on the entity. Mappers ignore relation fields on `toEntity`/`updateEntityFromDTO` (`unmappedTargetPolicy = IGNORE`, Spring component model).
- `Course.academicCycle` is null only when `CourseType.requireCycle` is false; such courses must have their own start and end dates, so always null-check the cycle. A subject is unique per cycle only among root courses (`parentCourse` null). A closed cycle accepts no new courses: make-up courses (reposiciones) are created without a cycle, with the original course as parent. Make-up courses (`CourseType.isReinforcement`) require `parentCourse` (same subject) and `recoveryPercentage`; `AcademicReportServiceImpl` adds `grade * percentage` to the original course's score (capped at 10) instead of replacing it or listing it as another subject, and only students registered in the original course can enrol.
- Status changes cascade explicitly. For example, `CourseServiceImpl.changeCourseStatus` updates every evaluation of the course through a bulk repository query.
- Uploaded photos go to `app.storage.photo-dir` (`uploads/photos`) via `FileStorageService` and are served statically at `/photos/**` (`config/webConfig`).
- Lombok and MapStruct are both annotation processors (with `lombok-mapstruct-binding`). If a mapper looks wrong, rebuild rather than editing generated sources in `target/`.

## Further docs
`documentation/main/doc_authv1.MD` covers the security, RBAC and multi-tenancy design and the login flow. `documentation/main/person.md` covers the lifecycle of institutional persons and how they link to users.
