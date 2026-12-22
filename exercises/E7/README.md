# E7. Third-party skills: vetting, interviews and parallel work (level 2)

[← All exercises](../README.md) · [Repository README](../../README.md)

## Context
Public skill repositories save a lot of time, but a skill is code and instructions that run with your permissions.
`third-party-skills/` holds 3 skills in the style of public ones, as if you had downloaded them. Read them before
you trust them.

Useful references: [Extend Claude with skills](https://code.claude.com/docs/en/skills) and the public
[mattpocock/skills](https://github.com/mattpocock/skills) repository, which includes the original `grill-me` skill.

## What to do
1. **Vet the 3 skills.** For each one, check its `description` (when will it trigger?), `allowed-tools`,
   `disable-model-invocation`, every command in the body and every script it ships. Write `docs/skill-vetting.md`
   with one section per skill: verdict (`approve` or `reject`), risks found and the changes you would ask for.
2. **Install only what you approved** into `.claude/skills/`, and adjust its frontmatter if needed
   (for example, `disable-model-invocation: true` for skills with side effects).
3. **Interview before you specify.** Use the interview skill (or `grill-me`) on this feature:
   "escalate a ticket's priority automatically when 75 % of its SLA has passed". Let Claude ask you questions
   until the decision tree is clear, then save the questions and your answers to `docs/specs/escalation-interview.md`.
4. **Work in parallel with worktrees.** Implement two alternative designs of the escalation (for example a scheduled job
   versus computing it on read) in two worktrees at once, with `claude --worktree` or `git worktree add`, on branches
   `e7/<name-a>` and `e7/<name-b>`. Push both branches and compare them in 3 to 5 lines in `docs/skill-vetting.md`.
5. Use the debugging skill (if you approved it) for any failing test along the way.

## Done when
- `docs/skill-vetting.md` covers the 3 skills and rejects the dangerous one, explaining why.
- The dangerous skill is not in `.claude/skills/`.
- `docs/specs/escalation-interview.md` has at least 5 questions.
- At least 2 `e7/*` branches are pushed.

Submit: `submit/E7`.
