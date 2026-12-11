# E3. Tests first (level 1)

[← All exercises](../README.md) · [Repository README](../../README.md)

Pick the variant that matches your role.

## Developer variant: "reopen ticket" endpoint with TDD (`submit/E3-dev`)

Story: as a support agent I want to reopen a resolved ticket when the customer says the problem is still there.

Business rules:
- `POST /api/tickets/{id}/reopen`.
- Only a `RESOLVED` ticket can be reopened. It becomes `IN_PROGRESS` if it has an assignee and `OPEN` if not; `resolvedAt` goes back to `null`.
- A `CLOSED`, `OPEN` or `IN_PROGRESS` ticket returns `409`. An unknown id returns `404`.

Suggested steps: `/spec` for the specification, then ask Claude to write the tests **first**,
check that they fail, and only then implement.

Done when:
- Hidden tests for the business rules above pass, along with the whole backend suite.
- Your own tests cover at least 80 % of the lines of `TicketService.reopen`.

## Tester variant: API suite for assignment (`submit/E3-tester`)

The `POST /api/tickets/{id}/assign` endpoint exists but has no tests.

Suggested steps: run `/test-plan` on the endpoint, review the plan, then ask Claude for the suite with REST Assured.

Done when:
- There is an `*Assign*Test` class in `backend/src/test/java/com/ticketflow/api/` and it passes against the current code.
- Your suite detects at least 4 of 5 mutants: the grader injects real bugs into `assign` and your suite must fail for each one.
