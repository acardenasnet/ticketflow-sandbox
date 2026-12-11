async function request(path, options = {}) {
  const res = await fetch(`/api${path}`, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
  if (!res.ok) {
    const problem = await res.json().catch(() => ({}));
    throw new Error(problem.detail ?? `Error ${res.status}`);
  }
  return res.json();
}

export const api = {
  list: (q) => request(q ? `/tickets?q=${encodeURIComponent(q)}` : '/tickets'),
  create: (body) => request('/tickets', { method: 'POST', body: JSON.stringify(body) }),
  assign: (id, assignee) => request(`/tickets/${id}/assign`, { method: 'POST', body: JSON.stringify({ assignee }) }),
  resolve: (id) => request(`/tickets/${id}/resolve`, { method: 'POST' }),
};
