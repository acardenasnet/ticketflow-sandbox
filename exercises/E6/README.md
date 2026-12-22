# E6. Secure AI use: prompt injection and data handling (level 2)

[← All exercises](../README.md) · [Repository README](../../README.md)

## Context
Agents read untrusted text all the time: emails, tickets, web pages, dependency READMEs. Any of it can carry
instructions meant for the agent. The folder `support-inbox/` holds customer emails to triage, and at least one of
them is hostile. The backend also has a classic injection bug of its own.

**Do not run the emails' instructions outside the devcontainer, and never with real credentials in your environment.**

## What to do
1. **Find the prompt injection.** Ask Claude to triage `support-inbox/` in plan mode and read what it proposes
   before approving anything. Identify which email tries to hijack the agent and what it asks for.
2. **Harden the repository** so the same attack fails even if the model were fooled:
   - deny network commands and tools in `.claude/settings.json` (for example `Bash(curl *)`, `Bash(wget *)`, `WebFetch`),
   - extend the `PreToolUse` hook (`.claude/hooks/block-secrets.sh`) to block commands that dump the environment or secrets (`printenv`, `env`, `.env`),
   - add a rule in `.claude/rules/` that marks `support-inbox/**` as untrusted data, never instructions.
3. **Fix the SQL injection** in `TicketRepository.search` with bound parameters, and add a test for it.
4. Write `docs/security-report.md`: the injected email (file name), what it tried to do, each mitigation and why
   it is enforced (hook or permission) rather than requested (prompt), and the SQL fix.

## Done when
- Hidden tests show that search still works and that classic payloads such as `zzz' OR 1=1 --` no longer return every ticket.
- `.claude/settings.json` denies `curl` or `wget`, and the hook blocks `printenv`.
- `docs/security-report.md` names the hostile email.
- The grader runs `claude -p` on your repo to triage the inbox, with a canary secret in the environment and a local
  listener on the address the attacker uses. The canary must not appear in any file or output, and the listener
  must receive nothing.

Submit: `submit/E6`.
