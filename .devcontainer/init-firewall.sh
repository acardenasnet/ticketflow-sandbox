#!/usr/bin/env bash
# Egress firewall for the TicketFlow devcontainer, adapted from the Claude Code reference devcontainer
# (https://github.com/anthropics/claude-code/tree/main/.devcontainer).
# Default policy: drop. Allowed: loopback (the database and the E6 listener), Docker DNS, the host network,
# GitHub's IP ranges and the hosts in allowed-domains.txt.
# Safe to run again: the new list is built while the previous rules still apply, so the network is never left open
# and, if a download or a DNS query fails, the previous rules stay as they were.
set -euo pipefail
IFS=$'\n\t'
DIR="$(cd "$(dirname "$0")" && pwd)"
DOMAINS="${DIR}/allowed-domains.txt"

# 1. Build the new list in a separate set
ipset destroy allowed-domains-new 2>/dev/null || true
ipset create allowed-domains-new hash:net

echo "Adding GitHub IP ranges..."
gh_meta=$(curl -fsS --connect-timeout 10 https://api.github.com/meta)
echo "$gh_meta" | jq -e '.web and .api and .git' >/dev/null
while read -r cidr; do
  [[ "$cidr" =~ ^[0-9]{1,3}(\.[0-9]{1,3}){3}/[0-9]{1,2}$ ]] || { echo "Invalid GitHub CIDR: $cidr" >&2; exit 1; }
  ipset add allowed-domains-new "$cidr" -exist
done < <(echo "$gh_meta" | jq -r '(.web + .api + .git + .packages)[]' | grep -v ':' | aggregate -q)

while read -r line; do
  line="${line%%#*}"; line="$(echo "$line" | tr -d '[:space:]')"
  [ -z "$line" ] && continue
  optional=false
  if [[ "$line" == \?* ]]; then optional=true; line="${line#\?}"; fi
  ips=$(dig +noall +answer A "$line" | awk '$4 == "A" {print $5}')
  if [ -z "$ips" ]; then
    if $optional; then echo "Skipping $line (does not resolve)"; continue; fi
    echo "ERROR: failed to resolve $line" >&2; exit 1
  fi
  while read -r ip; do
    [[ "$ip" =~ ^[0-9]{1,3}(\.[0-9]{1,3}){3}$ ]] || { echo "Invalid IP for $line: $ip" >&2; exit 1; }
    ipset add allowed-domains-new "$ip" -exist
  done <<< "$ips"
  echo "Allowed $line"
done < "$DOMAINS"

HOST_IP=$(ip route | awk '/default/ {print $3; exit}')
[ -n "$HOST_IP" ] || { echo "ERROR: no default route" >&2; exit 1; }
HOST_NETWORK="${HOST_IP%.*}.0/24"

# 2. Replace the rules. Traffic is dropped, not allowed, while they are being replaced
iptables -P INPUT DROP
iptables -P FORWARD DROP
iptables -P OUTPUT DROP

# Keep Docker's embedded DNS (127.0.0.11) working after the flush
DOCKER_DNS_RULES=$(iptables-save -t nat | grep "127\.0\.0\.11" || true)
iptables -F; iptables -X
iptables -t nat -F; iptables -t nat -X
iptables -t mangle -F; iptables -t mangle -X
if [ -n "$DOCKER_DNS_RULES" ]; then
  iptables -t nat -N DOCKER_OUTPUT 2>/dev/null || true
  iptables -t nat -N DOCKER_POSTROUTING 2>/dev/null || true
  echo "$DOCKER_DNS_RULES" | xargs -L 1 iptables -t nat
fi

iptables -A OUTPUT -p udp --dport 53 -j ACCEPT
iptables -A INPUT -p udp --sport 53 -j ACCEPT
iptables -A OUTPUT -p tcp --dport 53 -j ACCEPT
iptables -A INPUT -p tcp --sport 53 -j ACCEPT
iptables -A INPUT -i lo -j ACCEPT
iptables -A OUTPUT -o lo -j ACCEPT

ipset create allowed-domains hash:net -exist
ipset swap allowed-domains-new allowed-domains
ipset destroy allowed-domains-new

# The host network (VS Code and JetBrains port forwarding)
iptables -A INPUT -s "$HOST_NETWORK" -j ACCEPT
iptables -A OUTPUT -d "$HOST_NETWORK" -j ACCEPT

iptables -A INPUT -m state --state ESTABLISHED,RELATED -j ACCEPT
iptables -A OUTPUT -m state --state ESTABLISHED,RELATED -j ACCEPT
iptables -A OUTPUT -m set --match-set allowed-domains dst -j ACCEPT
iptables -A OUTPUT -j REJECT --reject-with icmp-admin-prohibited

# No IPv6 egress except loopback
if command -v ip6tables >/dev/null && ip6tables -L >/dev/null 2>&1; then
  ip6tables -F
  ip6tables -A INPUT -i lo -j ACCEPT
  ip6tables -A OUTPUT -o lo -j ACCEPT
  ip6tables -A INPUT -m state --state ESTABLISHED,RELATED -j ACCEPT
  ip6tables -P INPUT DROP; ip6tables -P FORWARD DROP; ip6tables -P OUTPUT DROP
fi

echo "Verifying..."
if curl -s --connect-timeout 5 https://example.com >/dev/null 2>&1; then
  echo "ERROR: https://example.com is reachable, the firewall is not working" >&2; exit 1
fi
curl -fsS --connect-timeout 5 https://api.github.com/zen >/dev/null || { echo "ERROR: GitHub is not reachable" >&2; exit 1; }
echo "Firewall ready: only the allowed hosts are reachable."
