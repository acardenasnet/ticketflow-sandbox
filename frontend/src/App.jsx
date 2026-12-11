import { useEffect, useState } from 'react';
import { api } from './api.js';
import { slaLabel, statusLabel } from './format.js';

export default function App() {
  const [tickets, setTickets] = useState([]);
  const [query, setQuery] = useState('');
  const [title, setTitle] = useState('');
  const [priority, setPriority] = useState('MEDIUM');
  const [error, setError] = useState(null);

  const load = (q) => api.list(q).then(setTickets).catch((e) => setError(e.message));

  useEffect(() => {
    load();
  }, []);

  async function onCreate(e) {
    e.preventDefault();
    setError(null);
    try {
      await api.create({ title, priority });
      setTitle('');
      await load(query);
    } catch (err) {
      setError(err.message);
    }
  }

  async function onResolve(id) {
    setError(null);
    try {
      await api.resolve(id);
      await load(query);
    } catch (err) {
      setError(err.message);
    }
  }

  return (
    <main style={{ fontFamily: 'sans-serif', maxWidth: 960, margin: '2rem auto' }}>
      <h1>TicketFlow</h1>

      <form onSubmit={onCreate} aria-label="New ticket">
        <input aria-label="Title" value={title} onChange={(e) => setTitle(e.target.value)} placeholder="Title" />
        <select aria-label="Priority" value={priority} onChange={(e) => setPriority(e.target.value)}>
          <option value="LOW">Low</option>
          <option value="MEDIUM">Medium</option>
          <option value="HIGH">High</option>
          <option value="CRITICAL">Critical</option>
        </select>
        <button type="submit">Create</button>
      </form>

      <form
        onSubmit={(e) => {
          e.preventDefault();
          load(query);
        }}
        aria-label="Search"
      >
        <input aria-label="Search" value={query} onChange={(e) => setQuery(e.target.value)} placeholder="Search" />
        <button type="submit">Search</button>
      </form>

      {error && <p role="alert">{error}</p>}

      <table>
        <thead>
          <tr>
            <th>#</th><th>Title</th><th>Status</th><th>Priority</th><th>Assignee</th><th>SLA</th><th></th>
          </tr>
        </thead>
        <tbody>
          {tickets.map((t) => (
            <tr key={t.id} data-testid={`ticket-${t.id}`}>
              <td>{t.id}</td>
              <td>{t.title}</td>
              <td>{statusLabel(t.status)}</td>
              <td>{t.priority}</td>
              <td>{t.assignee ?? '-'}</td>
              <td>{slaLabel(t)}</td>
              <td>
                {(t.status === 'OPEN' || t.status === 'IN_PROGRESS') && (
                  <button onClick={() => onResolve(t.id)}>Resolve</button>
                )}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </main>
  );
}
