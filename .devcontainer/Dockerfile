# TicketFlow sandbox development container.
# Ubuntu 24.04 with JDK 21, Node 22, .NET 8, Playwright Chromium and Claude Code,
# plus an egress firewall (init-firewall.sh) that only allows the hosts in allowed-domains.txt.
FROM mcr.microsoft.com/devcontainers/base:ubuntu-24.04

ARG NODE_VERSION=22.12.0
ARG PLAYWRIGHT_VERSION=1.66.0
ARG INSTALL_CLAUDE=true

ENV DEBIAN_FRONTEND=noninteractive \
    PLAYWRIGHT_BROWSERS_PATH=/ms-playwright \
    DEVCONTAINER=true

# Toolchain and firewall tools
RUN apt-get update && apt-get install -y --no-install-recommends \
      openjdk-21-jdk-headless dotnet-sdk-8.0 gh git jq less unzip xz-utils python3 \
      iptables ipset iproute2 dnsutils aggregate ca-certificates curl \
    && apt-get clean && rm -rf /var/lib/apt/lists/*

# Node.js from nodejs.org
RUN ARCH=$(dpkg --print-architecture | sed 's/amd64/x64/') \
    && curl -fsSL "https://nodejs.org/dist/v${NODE_VERSION}/node-v${NODE_VERSION}-linux-${ARCH}.tar.xz" \
       | tar -xJ -C /usr/local --strip-components=1 \
    && node --version

# Playwright Chromium and its system libraries, shared by every user (exercise E4, Playwright MCP).
# It must be the Chromium that both frontend/package-lock.json and the MCP version in .mcp.json expect: update them together,
# because the firewall does not allow downloading another one later.
RUN npx -y "playwright@${PLAYWRIGHT_VERSION}" install --with-deps chromium \
    && chmod -R a+rX /ms-playwright && rm -rf /root/.npm

# Firewall script. The vscode user may run it with sudo, and nothing else:
# without general sudo, Claude Code cannot turn the firewall off.
COPY init-firewall.sh allowed-domains.txt /usr/local/share/firewall/
RUN chmod 0755 /usr/local/share/firewall/init-firewall.sh \
    && rm -f /etc/sudoers.d/vscode \
    && echo "vscode ALL=(root) NOPASSWD: /usr/local/share/firewall/init-firewall.sh" > /etc/sudoers.d/firewall \
    && chmod 0440 /etc/sudoers.d/firewall

USER vscode
# Claude Code, native installer. Auto-updates are off in the container (see compose.yml).
RUN if [ "$INSTALL_CLAUDE" = true ]; then curl -fsSL https://claude.ai/install.sh | bash; fi
ENV PATH=/home/vscode/.local/bin:$PATH
RUN mkdir -p /home/vscode/.claude
