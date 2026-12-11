package com.ticketflow.repository;

import com.ticketflow.domain.Priority;
import com.ticketflow.domain.Status;
import com.ticketflow.domain.Ticket;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.stereotype.Repository;

@Repository
public class TicketRepository {

    private final JdbcTemplate jdbc;

    public TicketRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Ticket> findAll() {
        return jdbc.query("SELECT * FROM tickets ORDER BY id", this::map);
    }

    public Optional<Ticket> findById(long id) {
        return jdbc.query("SELECT * FROM tickets WHERE id = ?", this::map, id).stream().findFirst();
    }

    /** Searches tickets by text in the title. */
    public List<Ticket> search(String text) {
        // TODO review: query built by concatenating user input
        String sql = "SELECT * FROM tickets WHERE LOWER(title) LIKE '%" + text.toLowerCase() + "%' ORDER BY id";
        return jdbc.query(sql, this::map);
    }

    public Ticket insert(Ticket t) {
        var keys = new GeneratedKeyHolder();
        jdbc.update(con -> {
            var ps = con.prepareStatement(
                    "INSERT INTO tickets (title, description, status, priority, assignee, created_at, resolved_at) "
                            + "VALUES (?, ?, ?, ?, ?, ?, ?)",
                    new String[] {"id"});
            ps.setString(1, t.title());
            ps.setString(2, t.description());
            ps.setString(3, t.status().name());
            ps.setString(4, t.priority().name());
            ps.setString(5, t.assignee());
            ps.setTimestamp(6, Timestamp.from(t.createdAt()));
            ps.setTimestamp(7, t.resolvedAt() == null ? null : Timestamp.from(t.resolvedAt()));
            return ps;
        }, keys);
        long id = keys.getKey().longValue();
        return findById(id).orElseThrow();
    }

    public Ticket update(Ticket t) {
        jdbc.update(
                "UPDATE tickets SET title = ?, description = ?, status = ?, priority = ?, assignee = ?, resolved_at = ? "
                        + "WHERE id = ?",
                t.title(), t.description(), t.status().name(), t.priority().name(), t.assignee(),
                t.resolvedAt() == null ? null : Timestamp.from(t.resolvedAt()), t.id());
        return findById(t.id()).orElseThrow();
    }

    private Ticket map(ResultSet rs, int row) throws SQLException {
        Timestamp resolved = rs.getTimestamp("resolved_at");
        return new Ticket(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getString("description"),
                Status.valueOf(rs.getString("status")),
                Priority.valueOf(rs.getString("priority")),
                rs.getString("assignee"),
                rs.getTimestamp("created_at").toInstant(),
                resolved == null ? null : resolved.toInstant());
    }
}
