---
name: spec
description: Turns an issue or idea into a specification with a user story, Given/When/Then acceptance criteria and, when there is a design decision, an ADR. Use it when starting any new feature.
argument-hint: <issue number or description>
allowed-tools: Read, Grep, Glob, Write, Bash(gh issue view *)
---
1. Read issue $ARGUMENTS (with `gh issue view`) or the given description.
2. Find the affected code in backend/ and frontend/ and list the risks.
3. Write docs/specs/<slug>.md with: context, user story, Given/When/Then criteria, out of scope.
4. If there is a design decision, create docs/adr/NNNN-<slug>.md (context, decision, consequences).
5. End with the open questions for the human. Do not write code.
