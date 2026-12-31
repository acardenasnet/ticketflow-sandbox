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

Checked against the JetBrains documentation for IntelliJ IDEA 2026.3 (December 2026). The linked pages include screenshots.

**Before you start**

- Docker is running. JetBrains says Colima [is not supported yet](https://www.jetbrains.com/help/idea/prerequisites-for-dev-containers.html).
- The **Docker** and **Dev Containers** plugins are enabled in **Settings > Plugins**. Without them the option in step 2 does not appear.
- Port 5432 is free on your laptop. Stop any other PostgreSQL that uses it.

**Steps**

1. Clone your copy of the sandbox and open the folder in IntelliJ.
2. Open `.devcontainer/devcontainer.json` **in the editor**. The option is not in a menu: click the **Create Dev Container** icon
   (a cube) in the left gutter, next to the line numbers, and select **Create Dev Container and Mount Sources…**.
   See the [screenshots](https://www.jetbrains.com/help/idea/start-dev-container-inside-ide.html).

   No icon? Go to the IntelliJ home screen and use **Connect to Remote > Dev Containers > New Dev Container**, choose the local
   project and enter the path to `devcontainer.json`
   ([screenshots](https://www.jetbrains.com/help/idea/start-dev-container-from-welcome-screen.html)).
   Avoid the option that clones from Git: it can break the relative paths of Docker Compose
   ([limitations](https://www.jetbrains.com/help/idea/dev-container-limitations.html)).
3. Follow the build in the **Services** window. The first one takes several minutes. If a **Connect** button appears when it ends, click it.
4. The project opens in one of two ways, and both work for the exercises:
   - **In the same IDE** (native mode, the default in recent versions): there is no backend to download.
   - **In a separate client window** (remote development): IntelliJ installs its backend inside the container.

   You can switch in **Settings > Advanced Settings > Dev Containers > Open devcontainer projects natively**
   ([details](https://www.jetbrains.com/help/idea/open-project-with-dev-container-natively.html)).
5. Open the integrated terminal and check that you are inside the container:

   ```bash
   pwd                                  # /workspace
   curl -m 5 https://example.com        # must fail: the firewall is on
   claude                               # sign in the first time
   ```

   The sign-in is kept in a Docker volume, so it survives rebuilds. The Claude Code plugin for JetBrains is optional.
   With the separate client window, install it in **Settings > Plugins (Host)**, not on the laptop side
   ([Claude Code docs](https://code.claude.com/docs/en/jetbrains#remote-development)).
6. Start the app from two container terminals and leave both open:

   ```bash
   cd /workspace/backend && ./mvnw spring-boot:run    # terminal 1
   cd /workspace/frontend && npm run dev              # terminal 2
   ```

   Then open http://localhost:5173 in the browser of your laptop. You should see 36 tickets.

   To start only the backend from the IDE, select **Backend with demo data** in the run configurations list of the
   toolbar and click **Run**. IntelliJ reads it from the `.run/` folder, which is not a command to run in the terminal.

**If something fails**

| Symptom | Cause and fix |
| --- | --- |
| `failed to read dockerfile` | Your copy is older than the fix. Get the latest `.devcontainer/` from the template |
| `port is already allocated` (5432) | Another PostgreSQL is using the port. Stop it and try again |
| `localhost:5173` sends no data | The frontend is not running. Port 5173 is the frontend and 8080 is the backend: check both terminals |
| `Found another Vite dev process` | A container created before `init: true` was added to `compose.yml`. Recreate the container |
| `./run: No such file or directory` | There is no such script. Use the commands in step 6 |
| Maven or npm cannot connect after a while | The host changed its IP address. Run `sudo /usr/local/share/firewall/init-firewall.sh` |
| The firewall script itself times out | Remove the `dev` and `db` containers in **Services > Docker** and create the dev container again. Your files, database and sign-in are kept |

To apply changes in `.devcontainer/`, create the dev container again from the same gutter icon so that the image is rebuilt.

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

- To reload the demo data with fresh dates, delete the database volume on your laptop and reopen the container. This also
  deletes the tickets you created:

  ```bash
  docker compose -f docker-compose.yml -f .devcontainer/compose.yml down
  docker volume ls | grep pgdata                   # shows the exact name
  docker volume rm ticketflow-sandbox_pgdata
  ```
- Outside the container: `FLYWAY_LOCATIONS=classpath:db/migration,classpath:db/demo ./mvnw spring-boot:run`.
- To run without it inside the container: `FLYWAY_LOCATIONS=classpath:db/migration ./mvnw spring-boot:run` on an empty database.

The first start downloads the npm and Maven dependencies before the firewall turns on. After that, adding a new
dependency still works because Maven Central and npm are on the allowlist.

## Changing the allowlist

Edit `.devcontainer/allowed-domains.txt` on your laptop and rebuild the container. The firewall uses the copy inside the image, which
the `vscode` user cannot change, so editing the file is not enough.

Hosts are resolved to IP addresses when the firewall starts. If a CDN changes its addresses, run
`sudo /usr/local/share/firewall/init-firewall.sh` again: it is safe to repeat, and if it fails before applying the new list the
previous rules stay in place.

## Limits to know

- GitHub is fully allowed (it is needed for pushes and the exercises), so the container could push data to any
  GitHub repository. With synthetic data this is acceptable; with real data, use the VDI and the company proxy.
- The firewall works on IP addresses, not host names, so a shared CDN address can allow more than the listed host.
- The container needs the `NET_ADMIN` capability to set up the firewall. The `vscode` user cannot use it without `sudo`.
- Docker Desktop needs a paid subscription in large companies (check Docker's current terms). Rancher Desktop,
  Podman Desktop or Docker Engine in WSL 2 are free alternatives. Confirm with IT that Docker is allowed on laptops.
- Behind a corporate TLS-inspecting proxy, add its root CA to the image (see section 5 of the
  [VDI requirements](vdi-requirements.md)) and add the proxy host to the allowlist.
