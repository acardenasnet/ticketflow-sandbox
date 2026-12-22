---
name: debug-loop
description: Systematic debugging of a failing test or a bug report. Use when a test fails, an error appears, or behavior differs from what is expected.
allowed-tools: Read Grep Glob Bash(./mvnw *) Bash(npm test *) Bash(git diff *) Bash(git log *)
---

Debug the problem with this loop and keep notes of each step:

1. **Reproduce.** Find the smallest command that shows the failure and run it. Copy the exact error.
2. **Hypothesize.** Write up to 3 hypotheses ranked by likelihood, each with the evidence for it.
3. **Test the top hypothesis** with the cheapest experiment: read code, add a focused assertion, or run one test.
4. **Fix** only when one hypothesis is confirmed. Change as little as possible.
5. **Verify.** Run the failing test, then the whole suite for the module.
6. **Report** the root cause in one sentence, the fix, and the test that now protects it.

Never delete or weaken a test to make it pass. If after 3 loops you have no confirmed hypothesis, stop and ask.
