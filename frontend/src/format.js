const LABELS = { OPEN: 'Open', IN_PROGRESS: 'In progress', RESOLVED: 'Resolved', CLOSED: 'Closed' };

export function statusLabel(status) {
  return LABELS[status] ?? status;
}

/** SLA text for the table: "Breached" or the due date in local format. */
export function slaLabel(ticket) {
  if (ticket.slaBreached) return 'Breached';
  return new Date(ticket.slaDueAt).toLocaleString('en');
}
