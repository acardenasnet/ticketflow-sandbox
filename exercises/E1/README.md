# E1. Fix a bug using plan mode (level 1, common)

[← All exercises](../README.md) · [Repository README](../../README.md)

## Context
Support reports that tickets resolved right on time show up as SLA breached.
The policy is documented in `SlaService`.

## What to do
1. Open Claude Code at the repo root and switch to plan mode (`Shift+Tab`).
2. Ask Claude to find the root cause and propose a plan **before** editing anything. Review the plan.
3. Apply the fix and run `cd backend && ./mvnw test`.
4. Open a PR whose description explains the root cause in 2 or 3 lines.
5. Write in `docs/learning-log.md` the prompt you used to find the cause.

## Done when
- All backend tests pass, including hidden tests on the SLA limits for every priority.
- The PR explains the cause (reviewed by a certifier).

Submit: `submit/E1`.
