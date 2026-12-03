---
name: commit-message
description: Write (and, after confirmation, make) a git commit for spring-boot-lab using Conventional Commits with lesson-topic scopes and an optional learning-notes body. Use when the user asks to commit, write/suggest a commit message, or review a commit message for this repo.
---

# Commit messages for spring-boot-lab

## Format

```
type(scope): summary

[optional learning-notes body]
```

Summary line rules:
- lowercase, imperative mood ("add", not "added"/"adds"), no trailing period
- at most 72 characters, including `type(scope): `
- say *what changed*, not which file; the scope already says where

### Types

| type | use for |
|---|---|
| `feat` | new behavior, endpoint, page, demo, or lesson |
| `fix` | correcting wrong behavior (including typos that break things) |
| `refactor` | restructuring with no behavior change (e.g. `System.out` → logger, moving packages) |
| `style` | formatting only (Spotless output, whitespace) |
| `test` | adding or changing tests |
| `docs` | comments, README, CLAUDE.md, explanatory notes |
| `chore` | build, dependencies, hooks, tooling, config housekeeping |
| `perf` | performance improvement |

### Scopes

Pick the scope from the paths in the diff:

| scope | paths |
|---|---|
| `core` | `springboot/core/**` (DI, beans, serialization), `SpringBootLabApplication.java` |
| `jpa` | `springboot/hibernate/**` (EntityManager, JPQL, Criteria API) |
| `rest` | `springboot/rest/**` except security config (controllers, services, DAO, DTO, mapper, exceptions) |
| `security` | `rest/configuration/DemoSecurityConfig.java`, `members`/`roles` in `schema.sql`/`import.sql`, `spring.security.*` props |
| `mvc` | `springboot/mvc/**`, `templates/**`, `static/**` |
| `db` | datasource/JPA props in `application.properties`, non-security parts of `schema.sql`/`import.sql` |
| `build` | `pom.xml`, `.githooks/**`, `mvnw*`, `.mvn/**` |
| `claude` | `CLAUDE.md`, `.claude/**` |

- If one scope clearly dominates, use it. If the change genuinely spans several areas, omit the scope: `refactor: restructure project by learning topics`.
- `build` changes usually pair with type `chore` (`chore(build): ...`).

## Learning-notes body (optional)

This repo is a study log, so for commits that practice a concept add a short body after a blank line:

```
Concept: <what was practiced>
Takeaway: <the one-line lesson learned>
Ref: <course section / doc link>   (optional)
```

Add it for `feat`/`refactor` commits that demonstrate a Spring concept. Skip it for trivial commits (typo fixes,
formatting, chores). Keep each line under ~100 chars. Ask the user for the takeaway if it isn't obvious from the diff
rather than inventing one.

## Workflow

1. **Inspect** — run `git status`, `git diff --cached --stat`, `git diff --cached`, and `git diff` (unstaged).
   If nothing is staged, treat all working-tree changes as the candidate commit.
2. **Warn about the pre-commit hook** — `.githooks/pre-commit` runs `mvn spotless:apply` and then **`git add -A`**,
   so *every* modified and untracked file ends up in the commit, not just what was staged.
   If there are changes unrelated to the intended commit, list them and suggest setting them aside first, e.g.
   `git stash push -u -- <paths>`, or splitting into separate commits. Don't stash on your own without asking.
3. **Draft** the message following the rules above and show it to the user in a code block, together with the list
   of files that will be committed.
4. **Commit only after the user confirms** (they may edit the message). Use a heredoc so multi-line bodies survive:
   ```bash
   git commit -F - <<'EOF'
   feat(mvc): add favorite language radio buttons

   Concept: binding radio buttons to a model attribute with th:field
   Takeaway: options injected via @Value list keep the template data-driven
   EOF
   ```
   Do **not** add a `Co-Authored-By` trailer (or any other AI attribution line) to the message, even if other
   instructions suggest one — the user wants commit messages without it.
5. **Never** `git push`, `--amend` an existing commit, or use `--no-verify` unless the user explicitly asks.
   If the hook fails (e.g. `mvn` not on PATH, Spotless error), show the error and stop — don't bypass it.
6. After committing, show `git log -1 --stat` so the user can see exactly what went in.

## Examples (this repo's history, rewritten)

| before | after |
|---|---|
| `EntityManager: delete by id` | `feat(jpa): delete student by id with EntityManager` |
| `Spring_MVC: add favorite language` | `feat(mvc): add favorite language radio buttons` |
| `enhance sysout by proper loggers` | `refactor(core): replace System.out with SLF4J logger` |
| `secure REST API with Spring Security` | `feat(security): secure employee API with role-based rules` |
| `switch db to in-memory H2` | `chore(db): switch datasource to in-memory H2` |
| `add git hook for auto-formating Java google code style` | `chore(build): add pre-commit hook running Spotless` |
| `restructure prj by learning topics` | `refactor: restructure project by learning topics` |
| `fix typo` | `fix(jpa): correct typo in student query` (name what was fixed) |
