---
paths:
  - "backend/src/main/**"
---
# Backend conventions
- Controllers live in com.ticketflow.api and only translate HTTP; business logic goes in services.
- Use records for requests and responses.
- Always use bound parameters (?) with JdbcTemplate.
