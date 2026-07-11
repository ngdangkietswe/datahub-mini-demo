# Gemini Agent Instructions — try-datahub-mini-demo

> Project: **try-datahub-mini-demo** | Language: N/A | Framework: N/A
> Architecture: unknown

## Context Files (read before every task)
1. `docs/architecture/codebase-spec.md` — full codebase overview
2. `docs/architecture/data-model.md` — all entities and relationships
3. `specs/<feature>/03-feature-spec.md` — feature requirements (if applicable)

## Stack & Architecture
- **Architecture**: unknown

## General Conventions
- Follow existing patterns in the codebase strictly
- Maintain consistency with naming, file structure, and error handling already present
- Read `docs/architecture/codebase-spec.md` before making any change

## Spec-Driven Development
This project uses Spec-Driven Development. Before writing any code:
1. Locate the feature spec under `/specs/<feature-name>/`
2. Read files in order: `00-anti-hallucination.md` → `03-feature-spec.md` → `04-technical-design.md`
3. Follow the task list in `06-task-breakdown.md`

## Hard Rules
- Respect architecture boundaries — no cross-layer direct calls
- No new dependencies without explicit user confirmation
- No code outside declared scope
- Preserve all existing naming conventions exactly

## Output Format Preferences
- Explain changes before showing code
- Group related changes together
- Flag any assumption you make — do NOT silently decide
