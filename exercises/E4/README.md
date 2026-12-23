# E4. Safe changes (level 1)

[← All exercises](../README.md) · [Repository README](../../README.md)

## Developer variant: refactor the report (`submit/E4-dev`)

`backend/src/main/java/com/ticketflow/report/ReportService.java` works, but it has a method of almost 100 lines.
Refactor it without changing a single character of its output.

Suggested steps: ask Claude to write characterization tests first (they pin down the current output),
then refactor in small steps, running the tests after each one.

Done when:
- Hidden tests compare the text and CSV output with the original code's, byte for byte, across several scenarios.
- No method in `com.ticketflow.report` is longer than 30 lines.

## Tester variant: 3 stable e2e flows with Playwright (`submit/E4-tester`)

Write at least 3 complete flows in `frontend/e2e/`, for example:
create a ticket and see it in the list, search by text, resolve a ticket and see its status change.

Suggested steps: connect the Playwright MCP server (already in `.mcp.json`) so Claude can explore the UI,
and ask for tests that select by role or `data-testid`.

The devcontainer loads 32 demo tickets on top of the 4 seed tickets, and the grader does the same.
Make your tests create the data they need and find it by its own title or id, instead of counting rows
or depending on demo tickets: other runs create tickets too.

Done when:
- There are at least 3 new tests besides the smoke test.
- The suite passes 3 times in a row in CI (`--repeat-each=3`), against the real backend with PostgreSQL.
