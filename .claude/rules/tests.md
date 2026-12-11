---
paths:
  - "backend/src/test/**"
  - "frontend/e2e/**"
---
# Testing conventions
- API tests use REST Assured and @Import(TestClockConfig.class) for a fixed clock.
- Test names describe behavior: rejectsTicketWithoutTitle.
- Playwright: select by role or data-testid, never by CSS class.
