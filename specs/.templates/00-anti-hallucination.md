# Anti-Hallucination: {FEATURE_NAME}

> Generated at Phase 0 | Update after Phase 3

## Valid Sources
- `design/{feature}/converted/raw-ba-requirements.md`
- `docs/architecture/codebase-spec.md`
- `docs/architecture/data-model.md`
- `specs/{feature}/01-ba-analysis.md`
- `specs/{feature}/02-clarify-questions.md` (with answers)
- `specs/{feature}/03-feature-spec.md` ← **SOURCE OF TRUTH after Phase 3**

## FORBIDDEN
- [ ] Infer fields not in spec
- [ ] Add endpoints not in `05-api-design.md`
- [ ] Implement rules not mapped to REQ/BR
- [ ] Change architecture layers
- [ ] Install new dependencies

## Code Constraints
- All DTOs/Entities must match `03-feature-spec.md` Data Model section
- Only implement tasks listed in `06-task-breakdown.md`
- Test cases must map to Acceptance Criteria in `03-feature-spec.md`

## Checkpoints (mark before each phase)
- [ ] Read 00 before Phase 4
- [ ] Read 00 before Phase 5
- [ ] Read 00 before Phase 6
- [ ] Read 00 before writing any code
