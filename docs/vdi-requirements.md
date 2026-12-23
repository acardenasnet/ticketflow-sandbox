# VDI requirements

What each virtual desktop (VDI) needs to run the TicketFlow sandbox exercises with Claude Code.
Hand this page to IT. Without a VDI, the sandbox can run in its devcontainer instead: see [devcontainer.md](devcontainer.md).

## 1. Licenses and accounts (per person)

- **Claude Code access**, one of:
  - Claude **Team or Enterprise** seat that includes Claude Code (recommended: central admin, analytics and policies).
  - Individual Pro, Max or Ultra plan.
  - Claude Console API key (pay as you go).
  - Amazon Bedrock, Google Cloud's Agent Platform or Microsoft Foundry, if the company already uses one.
  - The free claude.ai plan does **not** include Claude Code.
- **GitHub account**, for the person's private copy of the sandbox.
- Certifiers only: a dedicated Anthropic API key with a low spend limit, used to grade exercise E2.

## 2. Virtual machine

| Item | Requirement |
| --- | --- |
| Operating system | Windows 10 1809+ or Windows Server 2019+ (WSL 2 recommended), Ubuntu 20.04+, Debian 10+ or macOS 13+ |
| CPU | 4 vCPU, x64 or ARM64 |
| RAM | 8 GB minimum, 16 GB if Docker runs on the VDI |
| Free disk | About 10 GB (JDK, Maven and npm caches, Playwright Chromium, PostgreSQL image) |
| Docker | Needs nested virtualization on the VDI. If that is not available, use a local or shared PostgreSQL 16 instead. Backend tests do not need a database (they use in-memory H2) |

## 3. Software

| Tool | Version | Used for |
| --- | --- | --- |
| Claude Code | Latest, native installer: `curl -fsSL https://claude.ai/install.sh \| bash` (macOS, Linux, WSL) or `irm https://claude.ai/install.ps1 \| iex` (PowerShell) | All exercises |
| Git | 2.31 or later | Repository, submissions |
| Git for Windows | Latest (native Windows only) | Gives Claude Code a Bash shell; the repo hook `.claude/hooks/block-secrets.sh` is a bash script |
| JDK | 21 (Eclipse Temurin recommended) | Backend. Maven is not needed: the repo ships `./mvnw`, which downloads Maven 3.9.11 |
| Node.js and npm | Node 22 | Frontend, Playwright, Playwright MCP server (`npx`) |
| Playwright Chromium | Matching the repo's `@playwright/test` | E2E tests: `npx playwright install chromium` (on Linux, `--with-deps` needs sudo) |
| Docker or PostgreSQL | Docker with Compose, or PostgreSQL 16 | Running the app locally and exercise E4 (tester) |
| IDE | IntelliJ IDEA or VS Code, with the Claude Code extension | Daily work |
| GitHub CLI (`gh`) | Optional | Used by the `/spec` skill to read issues |
| .NET SDK | 8, optional | Optional .NET exercise |

## 4. Network egress (HTTPS, port 443)

### Anthropic (from the official Claude Code documentation)

| Host | Purpose |
| --- | --- |
| `api.anthropic.com` | Claude API |
| `claude.ai`, `claude.com` | claude.ai account sign-in |
| `platform.claude.com` | Console sign-in and OAuth token exchange (needed for claude.ai sign-in too) |
| `sso.claude.com` | Sign-in for organizations that use SSO |
| `hcaptcha.com`, `*.hcaptcha.com` | Browser check during sign-in |
| `challenges.cloudflare.com` | Browser check during sign-in |
| `downloads.claude.ai` | Native installer and auto-updates |
| `registry.npmjs.org` | npx-launched MCP servers and plugins |
| `mcp-proxy.anthropic.com` | Optional: claude.ai connectors |
| `code.claude.com` | Optional: documentation lookups |
| `storage.googleapis.com` | Optional: plugin metadata |
| `http-intake.logs.us5.datadoghq.com`, `browser-intake-us5-datadoghq.com` | Optional telemetry; can be turned off with `DISABLE_TELEMETRY=1` |

### GitHub

`github.com`, `api.github.com`, `codeload.github.com`, `objects.githubusercontent.com`, `raw.githubusercontent.com`

### Package registries

| Host | Purpose |
| --- | --- |
| `repo.maven.apache.org` | Maven Central (backend dependencies and the Maven wrapper) |
| `registry.npmjs.org` | npm packages |

### To be confirmed by IT

These hosts were **not** taken from official documentation. They are the usual download hosts, but IT should confirm them (for example by watching the proxy log during a first install):

| Host | Purpose |
| --- | --- |
| `cdn.playwright.dev`, `playwright.download.prss.microsoft.com` | Playwright browser downloads |
| `registry-1.docker.io`, `auth.docker.io`, `production.cloudflare.docker.com` | Docker Hub (PostgreSQL image) |

## 5. Proxy and TLS inspection

- Set `HTTPS_PROXY` (and `NO_PROXY` for internal hosts). Claude Code does not support SOCKS proxies.
- If the proxy inspects TLS, install the corporate root CA in the OS trust store, and also:
  - Claude Code and npm: `NODE_EXTRA_CA_CERTS=/path/to/corp-ca.pem`
  - Java and Maven: import the CA into the JDK truststore (`keytool -importcert ... -cacerts`).
- Check the setup with `claude doctor` and `/status` inside Claude Code.

Sources: [Claude Code network configuration](https://code.claude.com/docs/en/network-config), [Claude Code setup](https://code.claude.com/docs/en/setup).
