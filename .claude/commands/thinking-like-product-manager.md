# Skill: thinking-like-product-manager

**Usage**: `/thinking-like-product-manager <design-folder-name>`

Analyze all documents in `design/<folder>/source/` and produce a structured business analysis document, thinking like an experienced Product Manager.

## Input
- All files in `design/$ARG/source/` (txt, md, docx-converted-to-md)

## Process

### Step 1 — Context Proposal
Summarize the product context: what system is this, who are the users, what problem is being solved.

### Step 2 — Capabilities
List all capabilities (features) implied by the raw requirements.

### Step 3 — User Stories
Write User Stories for each capability:
`As a <actor>, I want <action>, so that <value>`

### Step 4 — Requirements
Structured requirements table: ID | Description | Priority | Notes

### Step 5 — Business Rules
Explicit rules that constrain behavior: ID | Rule | Example

### Step 6 — Scenarios
Happy path + edge cases for each capability.

### Step 7 — Acceptance Criteria
Per requirement: Given / When / Then format.

### Step 8 — Data / API
Initial data fields and API sketches implied by the requirements.

### Step 9 — GAPs
List everything ambiguous, missing, or requiring a decision: ID | Issue | Type | Impact

## Output
Write the result to: `design/$ARG/converted/raw-ba-requirements.md`

## Rules
- Think like a PM: question vague requirements, surface hidden assumptions
- Write GAPs for everything unclear — do NOT assume
- Ask the user to resolve GAPs before proceeding
- After GAP resolution: update the file with answers inline
