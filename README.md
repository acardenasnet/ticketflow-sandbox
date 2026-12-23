# TicketFlow sandbox

Template repository for certifying the use of Claude Code across the software development lifecycle.
Each person creates their own **private** copy with **Use this template**, solves the exercises
and submits them with a `submit/<exercise>` tag. A certifier then grades the submission with GitHub Actions.

> **Start here: the exercise instructions live in [`exercises/`](exercises/README.md).**
> Read [`exercises/README.md`](exercises/README.md) first for the rules and how to submit, then open each exercise.

## Exercises

| Exercise | Level | Topic | Variant | Instructions |
| --- | --- | --- | --- | --- |
| E1 | 1 | Fix a bug using plan mode | Common | [exercises/E1](exercises/E1/README.md) |
| E2 | 1 | Context: CLAUDE.md and rules | Common | [exercises/E2](exercises/E2/README.md) |
| E3 | 1 | TDD (dev) or API test suite (tester) | dev / tester | [exercises/E3](exercises/E3/README.md) |
| E4 | 1 | Safe refactoring (dev) or stable e2e (tester) | dev / tester | [exercises/E4](exercises/E4/README.md) |
| E5 | 2 | Token cost: the right model for each step | Common | [exercises/E5](exercises/E5/README.md) |
| E6 | 2 | Secure AI use: prompt injection and SQL injection | Common | [exercises/E6](exercises/E6/README.md) |
| E7 | 2 | Third-party skills: vetting, interviews and worktrees | Common | [exercises/E7](exercises/E7/README.md) |

Suggested order: set up your environment ([Getting started](#getting-started)), then do E1 to E7 in order.
E3 has an optional GitHub Copilot variant reviewed by a certifier. Exercises E8 to E12 (level 3) will be published after the pilot.

## What is here

| Folder | Contents |
| --- | --- |
| `backend/` | Ticket API: Java 21, Spring Boot 3, Maven, Flyway, PostgreSQL. Tests with JUnit 5 and REST Assured |
| `frontend/` | JavaScript UI (React + Vite), tests with Vitest and e2e with Playwright |
| `.claude/` | Shared Claude Code configuration: permissions, hook, rules, `/spec` and `/test-plan` skills, `code-reviewer` subagent |
| `.mcp.json` | Playwright MCP server for the project |
| `exercises/` | **Exercise instructions** E1 to E7 (levels 1 and 2): [start here](exercises/README.md) |
| `support-inbox/` | Customer emails to triage in E6. **Untrusted input**: one of them is hostile |
| `third-party-skills/` | Downloaded skills to vet in E7. **Not installed**: one of them is unsafe |
| `docs/` | Specs, ADRs, test plans, your learning log, the [VDI requirements](docs/vdi-requirements.md) and the [devcontainer guide](docs/devcontainer.md) |
| `notifier-dotnet/` | Placeholder for the optional .NET exercise |

The code ships with bugs and technical debt **on purpose**: they are part of the exercises.
That is why, in the original template, `./mvnw verify` ends with 1 failing test.

## Getting started

```bash
# 1. Install Claude Code
curl -fsSL https://claude.ai/install.sh | bash      # macOS, Linux, WSL
# irm https://claude.ai/install.ps1 | iex           # Windows PowerShell

# 2. Local database and backend
docker compose up -d db
cd backend && ./mvnw spring-boot:run              # add FLYWAY_LOCATIONS=classpath:db/migration,classpath:db/demo for 32 demo tickets

# 3. Frontend (another terminal)
cd frontend && npm ci && npm run dev               # http://localhost:5173

# 4. Claude Code at the repo root
claude
```

**No VDI?** Open the repo in the devcontainer instead, from IntelliJ IDEA (Dev Containers) or VS Code (**Reopen in Container**).
It includes JDK 21, Node 22, .NET 8, Playwright Chromium, PostgreSQL and Claude Code, with an egress firewall
that only allows the hosts the exercises need, and it loads synthetic demo data. See [docs/devcontainer.md](docs/devcontainer.md).

Check that Claude sees the repo configuration with `/skills`, `/agents`, `/hooks` and `/mcp`.

## Submitting an exercise

1. Create your copy as **private**, so nobody can copy your solutions.
2. In your copy, go to **Settings > Collaborators** and add the certifier account with read access.
3. Push the exercise tag (see [How to submit](exercises/README.md)) and let your certifier know.

The grader, hidden tests and reference solutions live in a separate private repository, for certifiers only.
