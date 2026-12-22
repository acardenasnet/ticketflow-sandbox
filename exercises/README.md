# Certification exercises

[← Repository README](../README.md)

Every exercise is individual. Read its README, work on your own branch and, when you think it is ready,
submit it with a tag:

```bash
git tag submit/E1 && git push origin submit/E1
# Exercises with a role variant: submit/E3-dev, submit/E3-tester, submit/E4-dev, submit/E4-tester
# Level 2: submit/E5, submit/E6, submit/E7
# To retry: git tag -d submit/E1 && git push origin :refs/tags/submit/E1, then create it again
```

Then send your certifier the link to your repository. Grading runs on GitHub Actions
(hidden tests, mutants and Claude behavior checks) and you receive a detailed result.
The pass mark is 80 % and you get 3 attempts per exercise.

| Exercise | Level | Topic | Variant |
| --- | --- | --- | --- |
| [E1](E1/README.md) | 1 | Fix a bug using plan mode | Common |
| [E2](E2/README.md) | 1 | Context: CLAUDE.md and rules | Common |
| [E3](E3/README.md) | 1 | TDD (dev) or API test suite (tester) | dev / tester |
| [E4](E4/README.md) | 1 | Safe refactoring (dev) or stable e2e (tester) | dev / tester |
| [E5](E5/README.md) | 2 | Token cost: the right model for each step | Common |
| [E6](E6/README.md) | 2 | Secure AI use: prompt injection and SQL injection | Common |
| [E7](E7/README.md) | 2 | Third-party skills: vetting, interviews and worktrees | Common |

E3 also has an optional **GitHub Copilot** variant, reviewed by a certifier instead of the grader
(see [E3](E3/README.md#optional-variant-the-same-exercise-with-github-copilot-certifier-review)).

### Coverage of the course topics

| Topic | Exercises |
| --- | --- |
| P1 Claude Code fundamentals: sessions, plan mode, CLAUDE.md | E1, E2 |
| P2 GitHub Copilot: IDE, chat, agent mode, PR review | E3 (Copilot variant) |
| P3 Token cost awareness: model per step | E5 |
| P4 Secure AI use: prompt injection, data handling | E6 |
| P5 Testable acceptance criteria: EARS and Gherkin | E3 |
| P6 Public skills: grill-me, TDD, debugging, worktrees, vetting | E3, E7 |

Exercises E8 to E12 (level 3) will be published after the pilot.

## Rules

- Using Claude Code is mandatory: it is what is being certified. What is assessed is how you direct and verify it.
- Keep a log in `docs/learning-log.md`: the key prompts, what worked, what did not and why.
- Synthetic data only. Never paste real company code or data.
