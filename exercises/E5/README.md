# E5. Token cost awareness: the right model for each step (level 2)

[← All exercises](../README.md) · [Repository README](../../README.md)

## Context
Not every step needs the largest model. Searching the codebase is cheap work; planning a change across
layers is not. In this exercise you do the same task twice and measure the difference.

## The task
Add a `slaRemainingMinutes` field to every ticket returned by the API: the whole minutes left until the
SLA due date, or `0` if the due date has passed. `SlaService.remaining` already computes the duration.

## What to do
1. **Baseline run.** On a branch `e5-baseline`, do the task in headless mode with a single model and no subagents:
   `claude -p "<your prompt>" --model opus --output-format json > docs/e5-baseline.json`.
   The JSON includes `total_cost_usd`.
2. **Optimized run.** Create two subagents in `.claude/agents/`:
   - an `explorer` on `model: haiku` with read-only tools (`Read, Grep, Glob`), to map the code that must change;
   - an `implementer` on `model: sonnet` that makes the change and runs the tests.
   On your submission branch, do the task again with a main session that plans and delegates to those subagents.
   Save that run the same way to `docs/e5-optimized.json`.
3. Write `docs/cost-report.md` with a table of both runs (model per step, tokens, cost, time) and these two lines,
   with the values from the JSON files:

   ```text
   Baseline total: $0.00
   Optimized total: $0.00
   ```

4. Explain in 3 to 5 lines which steps you moved to a cheaper model and what quality you gave up, if any.

You can watch the cost of an interactive session with `/cost` (API key) or `/usage` (subscription).

## Done when
- Hidden API tests check `slaRemainingMinutes`, and the whole backend suite passes.
- `.claude/agents/` has a subagent on `haiku` without `Edit` or `Write` in its tools, and a subagent on another model.
- `docs/cost-report.md` has both total lines, and the optimized total is lower than the baseline total.

Submit: `submit/E5`.
