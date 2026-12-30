# Running the sandbox without a VDI: devcontainer

The sandbox ships a devcontainer (`.devcontainer/`) built on Docker Compose. Everyone gets the same toolchain,
and Claude Code runs **inside** the container with an egress firewall, so it can only see the repository and
reach a short list of hosts.

## Which option to use

| Option | Learning | Information security |
| --- | --- | --- |
| **Devcontainer + Compose** (recommended with synthetic data) | Same environment for everyone, inside VS Code or IntelliJ | Good: Claude only sees `/workspace`, egress limited to an allowlist |
| Docker Compose only (database in Docker, tools on the laptop) | More manual setup | Weaker: Claude runs on the laptop with access to the person's files and network |
| VDI ([requirements](vdi-requirements.md)) | Slower to provision, depends on IT | Strongest: IT controls the machine and the network. Use it for client code or data |

## What the container includes

- Ubuntu 24.04 with JDK 21, Node 22, .NET 8, Python 3, GitHub CLI, Playwright Chromium and Claude Code.
- PostgreSQL 16 as the `db` service of `docker-compose.yml`. The dev container shares its network, so the database is at
  `localhost:5432`, as in `.env.example`.
- An egress firewall (`.devcontainer/init-firewall.sh`), adapted from the
  [Claude Code reference devcontainer](https://code.claude.com/docs/en/devcontainer). Each time the container starts it
  drops all outgoing traffic except: loopback, DNS, the host network (IDE port forwarding), GitHub's IP ranges and the
  hosts in `.devcontainer/allowed-domains.txt` (Anthropic, Maven Central, npm, the VS Code marketplace, the JetBrains
  backend and plugin hosts and, optionally, GitHub Copilot).
- No Docker-in-Docker and no general `sudo`: the `vscode` user may only run the firewall script with `sudo`,
  so neither the person nor Claude Code can turn the firewall off from inside the container.

## How to open it

Install Docker first (Docker Desktop, Rancher Desktop or Docker Engine on Linux/WSL 2).

### IntelliJ IDEA

1. Clone your copy of the sandbox. In IntelliJ, open `.devcontainer/devcontainer.json` and click the
   **Create Dev Container and Mount Sources** icon in the gutter, or use
   **File > Remote Development > Dev Containers > New Dev Container** with your repository.
2. IntelliJ builds the container and installs its backend inside it. `devcontainer.json` asks for the IntelliJ backend
   and the Claude Code plugin (`customizations.jetbrains`).
3. Check that the Claude Code plugin is installed under **Settings > Plugins (Host)**. In remote development
   it must be on the container side, not only on your laptop. If it is missing, install it there from the Marketplace.
4. Open the integrated terminal. When it is ready, run `claude` and sign in. The sign-in is kept in a Docker volume,
   so it survives rebuilds.
5. Start the app from two container terminals, then open http://localhost:5173 on your laptop:

   ```bash
   cd /workspace/backend && ./mvnw spring-boot:run    # terminal 1
   cd /workspace/frontend && npm run dev              # terminal 2
   ```

   To start only the backend from the IDE, select **Backend with demo data** in the run configurations list of the
   toolbar and click **Run**. IntelliJ reads it from the `.run/` folder, which is not a command to run in the terminal.

### VS Code

1. Install the **Dev Containers** extension.
2. Open the repository and choose **Reopen in Container**. The first build takes a few minutes.
3. When the terminal shows `Firewall ready`, run `claude` and sign in.

## Demo data

The repository has two sets of synthetic data:

| Set | Where | When it loads |
| --- | --- | --- |
| Seed: 4 tickets (ids 1 to 4) | `backend/src/main/resources/db/migration/V2__seed_tickets.sql` | Always, including tests. The exercises and the grader depend on it: do not change it |
| Demo: 32 tickets (ids 1001 to 1032) | `backend/src/main/resources/db/demo/R__demo_tickets.sql` | When `FLYWAY_LOCATIONS` includes `classpath:db/demo`. The devcontainer sets it, so the data appears as soon as the backend starts |

The demo tickets mix every status, priority and assignee, with dates relative to the moment they load, so the list,
the search, the SLA flags and the report all have something to show. Tests never load them: they use the 4 seed tickets.

- To reload the demo data with fresh dates, run `docker compose down -v` on your laptop and reopen the container.
- Outside the container: `FLYWAY_LOCATIONS=classpath:db/migration,classpath:db/demo ./mvnw spring-boot:run`.
- To run without it inside the container: `FLYWAY_LOCATIONS=classpath:db/migration ./mvnw spring-boot:run` on an empty database.

The first start downloads the npm and Maven dependencies before the firewall turns on. After that, adding a new
dependency still works because Maven Central and npm are on the allowlist.

## Changing the allowlist

Edit `.devcontainer/allowed-domains.txt` and run `sudo /usr/local/share/firewall/init-firewall.sh`, or rebuild.
Hosts are resolved to IP addresses when the firewall starts; if a CDN changes its addresses, run the script again.

## Limits to know

- GitHub is fully allowed (it is needed for pushes and the exercises), so the container could push data to any
  GitHub repository. With synthetic data this is acceptable; with real data, use the VDI and the company proxy.
- The firewall works on IP addresses, not host names, so a shared CDN address can allow more than the listed host.
- The container needs the `NET_ADMIN` capability to set up the firewall. The `vscode` user cannot use it without `sudo`.
- Docker Desktop needs a paid subscription in large companies (check Docker's current terms). Rancher Desktop,
  Podman Desktop or Docker Engine in WSL 2 are free alternatives. Confirm with IT that Docker is allowed on laptops.
- Behind a corporate TLS-inspecting proxy, add its root CA to the image (see section 5 of the
  [VDI requirements](vdi-requirements.md)) and add the proxy host to the allowlist.
