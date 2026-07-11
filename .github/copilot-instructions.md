# GitHub Copilot Instructions — try-datahub-mini-demo

## Project Context
- **Name**: try-datahub-mini-demo
- **Type**: unknown | **Language**: N/A | **Framework**: N/A
- **Architecture**: unknown

## Stack & Architecture
- **Architecture**: unknown

## General Conventions
- Follow existing patterns in the codebase strictly
- Maintain consistency with naming, file structure, and error handling already present
- Read `docs/architecture/codebase-spec.md` before making any change

## Spec-Driven Context
When working on a feature:
1. Check `/specs/<feature>/03-feature-spec.md` for requirements
2. Check `/specs/<feature>/04-technical-design.md` for technical decisions
3. Check `/specs/<feature>/06-task-breakdown.md` for implementation plan
4. Check `docs/architecture/codebase-spec.md` for codebase context

## What NOT to do
- Do NOT suggest patterns not present in the codebase
- Do NOT add new libraries without checking existing stack
- Do NOT change error handling style — follow what exists
- Do NOT rename existing conventions

## Code Quality
- Write tests for all new business logic
- Follow existing test patterns in the project
- Handle error cases explicitly — no silent failures
