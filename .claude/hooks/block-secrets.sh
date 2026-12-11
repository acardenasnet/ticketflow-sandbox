#!/usr/bin/env bash
# Example PreToolUse hook: blocks touching .env files.
# Receives the event as JSON on stdin. Exiting with code 2 blocks the action,
# and the stderr text is shown to Claude as the reason.
# Exercise E7 extends it (destructive commands, formatting after edits, Stop with green tests).
input="$(cat)"
if echo "$input" | grep -Eq '"(file_path|command)"[^}]*\.env([^a-zA-Z]|$)'; then
  echo "Blocked by sandbox policy: .env files must not be read or edited" >&2
  exit 2
fi
exit 0
