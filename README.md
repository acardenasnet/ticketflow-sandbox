# TicketFlow sandbox

Template repository for certifying the use of Claude Code across the software development lifecycle.
Each person creates their own **private** copy with **Use this template**, solves the exercises in `exercises/`
and submits them with a `submit/<exercise>` tag. A certifier then grades the submission with GitHub Actions.

## What is here

| Folder | Contents |
| --- | --- |
| `backend/` | Ticket API: Java 21, Spring Boot 3, Maven, Flyway, PostgreSQL. Tests with JUnit 5 and REST Assured |
| `frontend/` | JavaScript UI (React + Vite), tests with Vitest and e2e with Playwright |
| `.claude/` | Shared Claude Code configuration: permissions, hook, rules, `/spec` and `/test-plan` skills, `code-reviewer` subagent |
| `.mcp.json` | Playwright MCP server for the project |
| `exercises/` | Exercise statements E1 to E4 (level 1) |
| `docs/` | Specs, ADRs, test plans and your learning log |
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
cd backend && ./mvnw spring-boot:run

# 3. Frontend (another terminal)
cd frontend && npm ci && npm run dev               # http://localhost:5173

# 4. Claude Code at the repo root
claude
```

You can also open the repo in the devcontainer (`.devcontainer/`), which includes JDK 21, Node 22, .NET 8, Docker and Claude Code.

Check that Claude sees the repo configuration with `/skills`, `/agents`, `/hooks` and `/mcp`.

## Submitting an exercise

1. Create your copy as **private**, so nobody can copy your solutions.
2. In your copy, go to **Settings > Collaborators** and add the certifier account with read access.
3. Push the exercise tag (see `exercises/README.md`) and let your certifier know.

The grader, hidden tests and reference solutions live in a separate private repository, for certifiers only.
