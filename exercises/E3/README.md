# E3. Tests first (level 1)

[← All exercises](../README.md) · [Repository README](../../README.md)

Pick the variant that matches your role. Both variants start with a testable specification.

## Step 1 (both variants): a testable specification

Use the `/spec` skill, then edit the result by hand. The spec must live in `docs/specs/` and contain:

- **Requirements in EARS notation**, at least 3, for example:
  - Event-driven: `When a RESOLVED ticket is reopened, the system shall set its status to IN_PROGRESS if it has an assignee.`
  - Unwanted behavior: `If the ticket does not exist, then the system shall respond with 404.`
  - Ubiquitous: `The system shall clear resolvedAt when a ticket is reopened.`
- **Acceptance scenarios in Gherkin**: a `Feature:` with at least 3 `Scenario:` blocks written with `Given` / `When` / `Then`.

Each Gherkin scenario should trace back to at least one EARS requirement.

## Developer variant: "reopen ticket" endpoint with TDD (`submit/E3-dev`)

Story: as a support agent I want to reopen a resolved ticket when the customer says the problem is still there.

Business rules:
- `POST /api/tickets/{id}/reopen`.
- Only a `RESOLVED` ticket can be reopened. It becomes `IN_PROGRESS` if it has an assignee and `OPEN` if not; `resolvedAt` goes back to `null`.
- A `CLOSED`, `OPEN` or `IN_PROGRESS` ticket returns `409`. An unknown id returns `404`.

Suggested steps: write the spec (Step 1), then ask Claude to turn the Gherkin scenarios into tests **first**,
check that they fail, and only then implement.

Done when:
- `docs/specs/` has a spec with at least 3 EARS requirements and a Gherkin feature with at least 3 scenarios.
- Hidden tests for the business rules above pass, along with the whole backend suite.
- Your own tests cover at least 80 % of the lines of `TicketService.reopen`.

## Tester variant: API suite and executable Gherkin for assignment (`submit/E3-tester`)

The `POST /api/tickets/{id}/assign` endpoint exists but has no tests.

Suggested steps: write the spec of the endpoint as it behaves today (Step 1), run `/test-plan` on it, review the plan,
then ask Claude for the suite with REST Assured and for executable Cucumber scenarios.

Cucumber is already in `backend/pom.xml`. Put the feature files in `backend/src/test/resources/features/`,
the step definitions in `backend/src/test/java/com/ticketflow/bdd/`, and a runner named `CucumberSuiteTest`:

```java
package com.ticketflow.bdd;

import org.junit.platform.suite.api.ConfigurationParameter;
import org.junit.platform.suite.api.IncludeEngines;
import org.junit.platform.suite.api.SelectClasspathResource;
import org.junit.platform.suite.api.Suite;

@Suite
@IncludeEngines("cucumber")
@SelectClasspathResource("features")
@ConfigurationParameter(key = "cucumber.glue", value = "com.ticketflow.bdd")
public class CucumberSuiteTest {}
```

Done when:
- `docs/specs/` has a spec with at least 3 EARS requirements and a Gherkin feature with at least 3 scenarios.
- There is an `*Assign*Test` class in `backend/src/test/java/com/ticketflow/api/` and it passes against the current code.
- Your suite detects at least 4 of 5 mutants: the grader injects real bugs into `assign` and your suite must fail for each one.
- `CucumberSuiteTest` runs at least 3 scenarios from `src/test/resources/features/` and they all pass.

## Optional variant: the same exercise with GitHub Copilot (certifier review)

For teams that also use GitHub Copilot. Do your variant (dev or tester) a second time on a separate branch
`e3-copilot`, this time with Copilot in the IDE:

1. Use Copilot Chat to explain the code and Copilot agent mode to implement or write the tests.
2. Open a PR from `e3-copilot` and request a review from Copilot on it.
3. Add a `Copilot vs Claude Code` section to `docs/learning-log.md`: what each tool did well,
   where each needed correction, and which one you would use for which step.

This variant is not graded automatically. A certifier reviews the PR, Copilot's review comments and your comparison.
