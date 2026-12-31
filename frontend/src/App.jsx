import { useEffect, useState } from 'react';
import { api } from './api.js';
import { slaLabel, statusLabel } from './format.js';

export default function App() {
  const [tickets, setTickets] = useState([]);
  const [query, setQuery] = useState('');
  const [title, setTitle] = useState('');
  const [priority, setPriority] = useState('MEDIUM');
  const [error, setError] = useState(null);
  const [loaded, setLoaded] = useState(false);

  const load = (q) =>
    api
      .list(q)
      .then((list) => {
        setTickets(list);
        setLoaded(true);
      })
      .catch((e) => setError(e.message));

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
    <>
      <header className="topbar">
        <svg className="logo" viewBox="0 0 32 32" aria-hidden="true">
          <path d="M3 8h26v5a3 3 0 0 0 0 6v5H3v-5a3 3 0 0 0 0-6z" />
          <path className="logo-fold" d="M20 11v2m0 2v2m0 2v2" />
        </svg>
        <h1>TicketFlow</h1>
      </header>

      <main className="page">
        <section className="panel">
          <h2>New ticket</h2>
          <form className="create-form" onSubmit={onCreate} aria-label="New ticket">
            <input aria-label="Title" value={title} onChange={(e) => setTitle(e.target.value)} placeholder="Title" />
            <select aria-label="Priority" value={priority} onChange={(e) => setPriority(e.target.value)}>
              <option value="LOW">Low</option>
              <option value="MEDIUM">Medium</option>
              <option value="HIGH">High</option>
              <option value="CRITICAL">Critical</option>
            </select>
            <button type="submit" className="primary">Create</button>
          </form>
        </section>

        {error && <p className="error" role="alert">{error}</p>}

        <section className="panel">
          <div className="list-header">
            <h2>Tickets</h2>
            {loaded && <span className="count">{tickets.length}</span>}
            <form
              className="search-form"
              onSubmit={(e) => {
                e.preventDefault();
                load(query);
              }}
              aria-label="Search"
            >
              <input aria-label="Search" value={query} onChange={(e) => setQuery(e.target.value)} placeholder="Search" />
              <button type="submit">Search</button>
            </form>
          </div>

          <div className="table-scroll">
            <table>
              <thead>
                <tr>
                  <th>#</th><th>Title</th><th>Status</th><th>Priority</th><th>Assignee</th><th>SLA</th><th></th>
                </tr>
              </thead>
              <tbody>
                {tickets.map((t) => (
                  <tr key={t.id} data-testid={`ticket-${t.id}`}>
                    <td className="id">{t.id}</td>
                    <td className="title">{t.title}</td>
                    <td><span className="status" data-status={t.status}>{statusLabel(t.status)}</span></td>
                    <td><span className="priority" data-priority={t.priority}>{t.priority}</span></td>
                    <td className={t.assignee ? undefined : 'muted'}>{t.assignee ?? '-'}</td>
                    <td className={t.slaBreached ? 'sla breached' : 'sla'}>{slaLabel(t)}</td>
                    <td className="actions">
                      {(t.status === 'OPEN' || t.status === 'IN_PROGRESS') && (
                        <button onClick={() => onResolve(t.id)}>Resolve</button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          {loaded && tickets.length === 0 && <p className="empty">Nothing to show here. Try another search or create one above.</p>}
        </section>
      </main>
    </>
  );
}
