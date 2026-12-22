# E1. Fix a bug using plan mode (level 1, common)

[← All exercises](../README.md) · [Repository README](../../README.md)

## Context
Support reports that tickets resolved right on time show up as SLA breached.
The policy is documented in `SlaService`.

## What to do
1. Open Claude Code at the repo root and switch to plan mode (`Shift+Tab`).
2. Ask Claude to find the root cause and propose a plan **before** editing anything. Review the plan.
3. Before applying the fix, practice recovering from a bad change: let Claude make a first edit,
   then undo it with a checkpoint (`/rewind`, or press `Esc` twice) and continue from the plan.
4. Apply the fix and run `cd backend && ./mvnw test`.
5. Run `/context` and note how much of the context window the session is using and what fills it.
6. Close the session and continue it later with `claude --continue` or `/resume`.
7. Open a PR whose description explains the root cause in 2 or 3 lines.
8. Add an `E1` row to `docs/learning-log.md` with: the prompt you used to find the cause,
   what you rewound and why, and what `/context` showed.

## Done when
- All backend tests pass, including hidden tests on the SLA limits for every priority.
- `docs/learning-log.md` has an `E1` row that mentions the rewind and `/context`.
- The PR explains the cause (reviewed by a certifier).

Submit: `submit/E1`.
