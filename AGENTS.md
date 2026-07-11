# AGENTS.md — Codex / OpenAI Agent Instructions

> Project: **try-datahub-mini-demo** | Type: unknown | Architecture: unknown

## Mandatory Pre-task Checklist
- [ ] Read `docs/architecture/codebase-spec.md`
- [ ] Read `docs/architecture/data-model.md`
- [ ] If working on a feature: read all files in `specs/<feature>/`
- [ ] Confirm scope with user before writing any code

## Stack & Architecture
- **Architecture**: unknown

## General Conventions
- Follow existing patterns in the codebase strictly
- Maintain consistency with naming, file structure, and error handling already present
- Read `docs/architecture/codebase-spec.md` before making any change

## Spec-Driven Pipeline
Each feature follows a structured pipeline under `/specs/<feature>/`:

| File | Role |
|------|------|
| `00-anti-hallucination.md` | Hard constraints — MUST read first |
| `01-ba-analysis.md` | Business requirements |
| `02-clarify-questions.md` | Resolved GAPs |
| `03-feature-spec.md` | **Source of truth** |
| `04-technical-design.md` | Technical decisions |
| `05-api-design.md` | API contracts |
| `06-task-breakdown.md` | Task list |

## Behavioral Rules
- Implement ONLY what is specified in `03-feature-spec.md`
- NEVER add business rules, fields, or endpoints not in spec
- NEVER refactor outside the task scope
- Always run existing tests before declaring a task done
- If blocked by ambiguity → output a list of clarifying questions, do NOT guess

## Testing Requirements
- Every new function must have at least one test
- Test file naming: same as source file with test suffix
- Mock external dependencies (DB, HTTP, queue)
