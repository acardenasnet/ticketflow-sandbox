INSERT INTO tickets (title, description, status, priority, assignee, created_at, resolved_at) VALUES
('Cannot log in', 'Error 500 on sign-in', 'OPEN', 'CRITICAL', NULL, TIMESTAMP '2026-01-05 09:00:00', NULL),
('Duplicate invoice', 'Customer received two invoices', 'IN_PROGRESS', 'HIGH', 'ana', TIMESTAMP '2026-01-05 10:00:00', NULL),
('Change portal logo', NULL, 'RESOLVED', 'LOW', 'luis', TIMESTAMP '2026-01-03 08:00:00', TIMESTAMP '2026-01-04 08:00:00'),
('Monthly report is slow', 'Takes more than 2 minutes', 'OPEN', 'MEDIUM', NULL, TIMESTAMP '2026-01-06 12:00:00', NULL);
