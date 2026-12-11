---
name: test-plan
description: Builds a test plan from a story or spec, with positive, negative, edge and security cases, each with priority and type (unit, API, e2e). Use it before writing tests for a feature.
argument-hint: <spec path or issue number>
allowed-tools: Read, Grep, Glob, Write
---
1. Read spec $ARGUMENTS and the affected code in backend/ and frontend/.
2. Write docs/test-plans/<slug>.md with a table: id, description, data, expected result, type, priority.
3. Mark which cases the existing tests already cover.
4. Propose where each new test goes: JUnit (service), REST Assured (API) or Playwright (e2e).
