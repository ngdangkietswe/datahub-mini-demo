# Skill: analyze-ba

**Usage**: `/analyze-ba <feature-folder-name>`

Full Spec-Driven pipeline: from analyzed BA document to implementation-ready task breakdown.

## Prerequisites
- `design/<feature>/converted/raw-ba-requirements.md` must exist
- `docs/architecture/codebase-spec.md` must exist
- `docs/architecture/data-model.md` must exist

## Output Directory
All files written to: `specs/<feature>/`

---

## Phase 0 — Init

Create:
- `specs/<feature>/00-anti-hallucination.md` — list all valid source files, forbidden behaviors, mandatory constraints
- `specs/<feature>/00-run-ledger.md` — execution log table (Phase | Action | File | Status)

Log Phase 0 completion in ledger.

---

## Phase 1 — BA Analysis

Parse `raw-ba-requirements.md` into structured form.

Write `specs/<feature>/01-ba-analysis.md`:
- Context (bối cảnh)
- Actors
- Requirements table (ID | Description | Priority | Notes)
- Business Rules table (ID | Rule | Example | Error when violated)
- Data fields table
- Edge Cases
- NFRs
- GAPs (resolved from thinking-pm phase)

**Feature Sizing** (append at bottom):
| Size | Criteria |
|------|----------|
| XS | 1-2 endpoints, no new table, no external API |
| S/LITE | ≤5 endpoints, ≤1 new table, no complex integration |
| M | 6-10 endpoints, 2-3 new tables, or 1 external API |
| L | >10 endpoints, >3 new tables, multiple integrations |

LITE mode = skip Phase 4 (API design) and abbreviate Phase 3.

Log Phase 1 in ledger. **PAUSE** — ask user to confirm before continuing.

---

## Phase 2 — Clarify

Identify remaining ambiguities not resolved in Phase 1.

Write `specs/<feature>/02-clarify-questions.md`:
- Functional questions
- Data questions
- Edge case questions
- Assumptions (dev-inferred, needs confirm Y/N)

**PAUSE** — present questions to user. Wait for answers. Update file with answers. Do NOT proceed until all blocking questions are answered.

---

## Phase 3 — Feature Spec

Write `specs/<feature>/03-feature-spec.md` — **this is the Source of Truth**:
- Overview
- User Stories (confirmed)
- Requirements (final, with Priority)
- Business Rules (final)
- API Contract (per endpoint: method, path, auth, request, response, errors)
- Data Model (new tables + modified tables, field-level detail)
- State Flow diagrams (text/ASCII)
- Error Scenarios table
- Acceptance Criteria (Given/When/Then, mapped to REQ ID)
- Security Considerations
- Design Decisions & Constraints table
- Anti-hallucination & Guardrails section

**PAUSE** — present to user for review. Accept amendments. Update file. Log in ledger.

---

## Phase 4 — Technical Design

*(Skip if LITE mode)*

Write `specs/<feature>/04-technical-design.md`:
- Architecture context (from codebase-spec.md)
- Impact Analysis (new files, modified files, DB changes, breaking changes)
- File Changes table (Path | Type | Change | Description | REQ mapping)
- Database Migration (SQL scripts)
- Detailed Design per REQ (flow diagrams in text, method signatures)
- Dependencies between tasks

Log Phase 4 in ledger.

---

## Phase 5 — API Design

*(Abbreviated in LITE mode)*

Write `specs/<feature>/05-api-design.md`:
- Full API contract for each endpoint
- Request/Response schemas (JSON)
- Error codes and messages
- Auth requirements
- Validation rules per field

Log Phase 5 in ledger.

---

## Phase 6 — Task Breakdown

Write `specs/<feature>/06-task-breakdown.md`:
- Task list table: ID | Task | Type | File(s) | REQ mapping | Estimated complexity | Dependencies
- Task types: NEW_FILE | MODIFY | SQL | TEST | CONFIG
- Ordered by implementation sequence (dependencies first)
- Explicit acceptance check per task (maps to AC in Phase 3)

Log Phase 6 in ledger. Update `00-anti-hallucination.md` with final source list.

---

## Anti-Hallucination Rules (enforced throughout)
- Every field, endpoint, and rule MUST map to a REQ or BR in `01-ba-analysis.md`
- NEVER add business logic not in spec
- NEVER change architecture style
- NEVER create files outside `specs/<feature>/`
- If uncertain → write a GAP entry, do NOT guess
