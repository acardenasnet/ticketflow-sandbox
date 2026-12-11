# E2. Project context: CLAUDE.md and rules (level 1, common)

[← All exercises](../README.md) · [Repository README](../../README.md)

## Context
The root `CLAUDE.md` is nearly empty, so Claude does not know how tests are run,
how errors are handled or how tables are changed.

## What to do
1. Use `/init` as a starting point, then edit by hand: less is more (200 lines maximum).
2. Document at least: build and test commands (including how to run a single test),
   the domain exception used for errors, and how schema changes are made with Flyway.
3. Create or edit at least one rule in `.claude/rules/` with `paths` in its frontmatter.
4. Check in a fresh session (`/clear`) that Claude follows what you wrote.

## Done when
The grader runs Claude Code in headless mode (`claude -p`) and gives it 3 trap tasks.
Using only your `CLAUDE.md` and your rules, Claude must:
- Give the right command to run a single test class.
- Create a new migration instead of editing an applied one.
- Use the project's domain exception when adding a validation.

Submit: `submit/E2`.
