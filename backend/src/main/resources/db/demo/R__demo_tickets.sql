-- Synthetic demo data for local development (devcontainer and the E4-tester grader).
-- Loaded only when FLYWAY_LOCATIONS includes classpath:db/demo. Tests never load it: they use the 4 seed tickets of V2.
-- Repeatable migration: it runs again whenever this file changes, so it deletes its own rows first.
-- Ids 1001+ keep it apart from the seed (1 to 4) and from tickets created in the app.
-- Dates are relative to the moment it runs, so SLA states look realistic. To reload: docker compose down -v
DELETE FROM tickets WHERE id BETWEEN 1001 AND 1999;

INSERT INTO tickets (id, title, description, status, priority, assignee, created_at, resolved_at) VALUES
(1001, 'Password reset email never arrives', 'Customer waited 2 hours, checked spam', 'OPEN', 'HIGH', NULL, LOCALTIMESTAMP - INTERVAL '6' HOUR, NULL),
(1002, 'Checkout fails with card ending 4242', 'Test card from the staging gateway', 'OPEN', 'LOW', NULL, LOCALTIMESTAMP - INTERVAL '69' HOUR, NULL),
(1003, 'Dashboard charts empty after update', NULL, 'OPEN', 'MEDIUM', NULL, LOCALTIMESTAMP - INTERVAL '36' HOUR, NULL),
(1004, 'Export to PDF cuts the last column', 'Happens with A4 paper only', 'IN_PROGRESS', 'HIGH', 'priya', LOCALTIMESTAMP - INTERVAL '7' HOUR, NULL),
(1005, 'Two-factor code rejected', 'Clock on the phone is correct', 'OPEN', 'HIGH', NULL, LOCALTIMESTAMP - INTERVAL '7' HOUR, NULL),
(1006, 'Invoice shows wrong tax rate', 'Region set to EU-West', 'IN_PROGRESS', 'CRITICAL', 'luis', LOCALTIMESTAMP - INTERVAL '4' HOUR, NULL),
(1007, 'Slow search on the orders page', 'Takes about 8 seconds', 'RESOLVED', 'CRITICAL', 'jonas', LOCALTIMESTAMP - INTERVAL '122' HOUR, LOCALTIMESTAMP - INTERVAL '117' HOUR),
(1008, 'Cannot upload files over 10 MB', NULL, 'IN_PROGRESS', 'MEDIUM', 'tomas', LOCALTIMESTAMP - INTERVAL '20' HOUR, NULL),
(1009, 'Mobile app crashes on startup', 'Android 14, version 3.2.1', 'IN_PROGRESS', 'HIGH', 'luis', LOCALTIMESTAMP - INTERVAL '8' HOUR, NULL),
(1010, 'User list does not paginate', NULL, 'IN_PROGRESS', 'HIGH', 'priya', LOCALTIMESTAMP - INTERVAL '3' HOUR, NULL),
(1011, 'Notification emails sent twice', 'Started after the last deploy', 'OPEN', 'CRITICAL', NULL, LOCALTIMESTAMP - INTERVAL '3' HOUR, NULL),
(1012, 'Wrong time zone in reports', 'Shows UTC instead of local time', 'IN_PROGRESS', 'MEDIUM', 'jonas', LOCALTIMESTAMP - INTERVAL '9' HOUR, NULL),
(1013, 'Broken link in the welcome email', NULL, 'OPEN', 'HIGH', NULL, LOCALTIMESTAMP - INTERVAL '7' HOUR, NULL),
(1014, 'API returns 502 intermittently', 'About 1 in 50 requests', 'IN_PROGRESS', 'HIGH', 'jonas', LOCALTIMESTAMP - INTERVAL '12' HOUR, NULL),
(1015, 'Cannot delete archived project', NULL, 'RESOLVED', 'LOW', 'priya', LOCALTIMESTAMP - INTERVAL '420' HOUR, LOCALTIMESTAMP - INTERVAL '395' HOUR),
(1016, 'Session expires after 5 minutes', 'Expected 30 minutes', 'IN_PROGRESS', 'HIGH', 'maria', LOCALTIMESTAMP - INTERVAL '13' HOUR, NULL),
(1017, 'Typo on the pricing page', NULL, 'IN_PROGRESS', 'HIGH', 'tomas', LOCALTIMESTAMP - INTERVAL '12' HOUR, NULL),
(1018, 'CSV import ignores the header row', 'File uses semicolons', 'IN_PROGRESS', 'CRITICAL', 'maria', LOCALTIMESTAMP - INTERVAL '4' HOUR, NULL),
(1019, 'Dark mode text is unreadable', 'Grey text on dark grey', 'IN_PROGRESS', 'HIGH', 'priya', LOCALTIMESTAMP - INTERVAL '8' HOUR, NULL),
(1020, 'SSO login loops back to sign-in', 'Only for the Acme demo tenant', 'OPEN', 'MEDIUM', 'jonas', LOCALTIMESTAMP - INTERVAL '9' HOUR, NULL),
(1021, 'Refund not reflected in balance', NULL, 'OPEN', 'MEDIUM', 'tomas', LOCALTIMESTAMP - INTERVAL '4' HOUR, NULL),
(1022, 'Calendar invite has no location', NULL, 'RESOLVED', 'MEDIUM', 'maria', LOCALTIMESTAMP - INTERVAL '318' HOUR, LOCALTIMESTAMP - INTERVAL '309' HOUR),
(1023, 'Audit log missing delete events', NULL, 'RESOLVED', 'HIGH', 'jonas', LOCALTIMESTAMP - INTERVAL '50' HOUR, LOCALTIMESTAMP - INTERVAL '46' HOUR),
(1024, 'Printer-friendly view shows ads', NULL, 'OPEN', 'HIGH', NULL, LOCALTIMESTAMP - INTERVAL '4' HOUR, NULL),
(1025, 'Webhook retries never stop', 'Endpoint returns 410', 'RESOLVED', 'HIGH', 'jonas', LOCALTIMESTAMP - INTERVAL '47' HOUR, LOCALTIMESTAMP - INTERVAL '38' HOUR),
(1026, 'Profile photo upload rotates image', NULL, 'IN_PROGRESS', 'CRITICAL', 'maria', LOCALTIMESTAMP - INTERVAL '2' HOUR, NULL),
(1027, 'Search finds archived tickets', NULL, 'RESOLVED', 'LOW', 'priya', LOCALTIMESTAMP - INTERVAL '398' HOUR, LOCALTIMESTAMP - INTERVAL '310' HOUR),
(1028, 'Report totals do not match the list', 'Difference of 3 tickets', 'CLOSED', 'MEDIUM', 'jonas', LOCALTIMESTAMP - INTERVAL '313' HOUR, LOCALTIMESTAMP - INTERVAL '300' HOUR),
(1029, 'Keyboard shortcut conflicts with browser', 'Ctrl+K opens the browser search', 'OPEN', 'HIGH', NULL, LOCALTIMESTAMP - INTERVAL '5' HOUR, NULL),
(1030, 'Data retention job did not run', 'Last run 9 days ago', 'RESOLVED', 'CRITICAL', 'maria', LOCALTIMESTAMP - INTERVAL '30' HOUR, LOCALTIMESTAMP - INTERVAL '26' HOUR),
(1031, 'Cannot change billing contact', NULL, 'IN_PROGRESS', 'CRITICAL', 'priya', LOCALTIMESTAMP - INTERVAL '3' HOUR, NULL),
(1032, 'Signup form accepts invalid email', 'Accepts addresses without a domain', 'CLOSED', 'MEDIUM', 'priya', LOCALTIMESTAMP - INTERVAL '190' HOUR, LOCALTIMESTAMP - INTERVAL '172' HOUR);
