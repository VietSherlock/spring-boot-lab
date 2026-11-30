# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## What this is

A personal learning sandbox for Spring Boot 4.0 (Java 17). Code is written to demonstrate concepts, so it intentionally
contains alternative implementations side by side, large commented-out blocks showing "the other way", and explanatory
comments. Keep that style: when changing an approach, prefer commenting out the old variant with a note over deleting
it, unless asked otherwise.

## Commands

Use the Maven wrapper (`./mvnw` in Git Bash, `mvnw.cmd` in PowerShell).

```bash
./mvnw spring-boot:run                 # run app on http://localhost:2406
./mvnw test                            # all tests
./mvnw test -Dtest=SpringBootLabApplicationTests#contextLoads   # single test
./mvnw spotless:apply                  # format (Google Java Format, 2-space indent)
./mvnw spotless:check                  # verify formatting
./mvnw package                         # build executable jar
```

Useful URLs once running: Swagger UI `/swagger-ui.html`, H2 console `/h2-console` (JDBC URL `jdbc:h2:mem:springbootlab`,
user `sa`), actuator `/actuator/*`, Thymeleaf form `/mvc/showForm/v2`.

## Build/commit gotchas

- **Pre-commit hook** (`.githooks/pre-commit`) runs `mvn spotless:apply` and then `git add -A` — it stages *every*
  change in the working tree, not just what you staged. Any Maven run sets `core.hooksPath=.githooks` via
  `exec-maven-plugin` in the `initialize` phase. The hook calls `mvn`, not the wrapper, so Maven must be on PATH.
- **Resource filtering is on** for `src/main/resources`: `@app.version@` in `application.properties` is replaced at
  build time. Avoid literal `@...@` tokens in resource files (SQL, templates, CSS) or they may be substituted.
- **Annotation processors**: Lombok must stay before MapStruct in `maven-compiler-plugin` `annotationProcessorPaths`.
  MapStruct mappers (`@Mapper(componentModel = "spring")`) are generated at compile time — rebuild after editing them.
- Jackson 3 is in use (`tools.jackson.databind.*`, e.g. `JsonMapper`), not `com.fasterxml.jackson.databind`.

## Architecture

Root package `com.vietlnn.springbootlab`; topics live under `springboot/`, each a self-contained lesson area:

- `core/` — DI basics: `Coach` interface with multiple implementations demonstrating `@Primary`, `@Qualifier`, `@Lazy`,
  `@PostConstruct`, and manual `@Bean` registration in `SportConfig` (bean id `swimCoachId`). `serialization/` is a
  plain `main()` demo (not Spring) that writes `fileSerialization.txt` at repo root.
- `hibernate/jpa/` — raw `EntityManager` DAO (`StudentDAOImpl`) with JPQL and Criteria API queries. Driven by the
  `CommandLineRunner` in `SpringBootLabApplication`, where demo calls are toggled by commenting/uncommenting.
- `rest/` — Employee CRUD API at `/api/employees`, layered Controller → Service → (Repository | DAO) → DB. There are two
  `EmployeeService` implementations: `EmployeeServiceImpl` (Spring Data `JpaRepository`, marked `@Primary`, the one
  actually injected) and `EmployeeServiceWithDaoImpl` (generic `BaseDao`/`AbstractJpaDao` over `EntityManager`, with
  explicit `@Transactional`). DTO↔entity mapping via MapStruct (`BaseMapper<E,D>`, one mapper per entity). Errors: throw
  `NotFoundException`/`BadRequestException`, translated to `ErrorResponse` JSON by `RestExceptionHandler`
  (`@ControllerAdvice`). `StudentRestController` is a separate in-memory demo.
- `mvc/` — Thymeleaf form demo under `/mvc`; templates in `src/main/resources/templates`, dropdown options injected from
  `student.*` properties.

### Security

`rest/configuration/DemoSecurityConfig` applies to the whole app: HTTP Basic, CSRF disabled, H2 console permitted, every
other request requires authentication. Users come from JDBC (`JdbcUserDetailsManager`) against a **custom schema**
(`members`/`roles` tables, not Spring's default `users`/`authorities`). Role rules on `/api/employees`: GET → EMPLOYEE,
POST/PUT/PATCH → MANAGER, DELETE → ADMIN. Seed users `john` (EMPLOYEE), `mary` (+MANAGER), `susan` (+ADMIN) with bcrypt
passwords. When adding new endpoints, remember they are locked behind auth by default.

### Database

In-memory H2 by default (MySQL/Postgres configs are commented in `application.properties`). Startup order matters:

1. `schema.sql` creates the security tables (`members`, `roles`) — these are not JPA entities.
2. Hibernate `ddl-auto=create` drops/recreates tables for JPA entities.
3. `import.sql` (Hibernate-specific, runs after schema creation, one row per `INSERT`) seeds employees, products,
   members and roles.

`spring.main.lazy-initialization=true` is set globally, so bean wiring errors may only surface when an endpoint is first
hit, not at startup.

@pom.xml