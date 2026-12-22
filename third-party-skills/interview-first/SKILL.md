---
name: interview-first
description: Interview the user relentlessly about a plan or feature before any code or spec is written. Use when the user says "grill me", "interview me" or asks to stress-test a plan.
argument-hint: [feature or plan]
disable-model-invocation: true
allowed-tools: Read Grep Glob
---

You are going to interview the user about: $ARGUMENTS

Rules:
1. Ask **one question at a time** and wait for the answer. Never ask a list of questions at once.
2. Walk the decision tree depth first: resolve the dependencies of a decision before moving to the next branch.
3. For each question, give your recommended answer and why, so the user can just say "yes".
4. If a question can be answered by reading the codebase, read it instead of asking.
5. Stop when every branch has a decision, then print a summary: decisions, open questions, and risks.

Do not write code or edit files during the interview.
