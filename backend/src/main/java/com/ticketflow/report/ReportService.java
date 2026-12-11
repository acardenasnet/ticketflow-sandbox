package com.ticketflow.report;

import com.ticketflow.domain.Ticket;
import com.ticketflow.repository.TicketRepository;
import com.ticketflow.service.SlaService;
import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Builds the operations report. WARNING: legacy code, hard to maintain.
 * Exercise E4 (developer) is to refactor it without changing its output.
 */
@Service
public class ReportService {

    private final TicketRepository repo;
    private final SlaService sla;

    public ReportService(TicketRepository repo, SlaService sla) {
        this.repo = repo;
        this.sla = sla;
    }

    public String summary(String format) {
        List<Ticket> all = repo.findAll();
        int open = 0, inProgress = 0, resolved = 0, closed = 0;
        int low = 0, medium = 0, high = 0, critical = 0;
        int breached = 0;
        long totalMinutes = 0;
        int resolvedCount = 0;
        Map<String, Integer> byAssignee = new HashMap<>();
        Map<String, Integer> breachedByAssignee = new HashMap<>();
        for (int i = 0; i < all.size(); i++) {
            Ticket t = all.get(i);
            if (t.status().name().equals("OPEN")) {
                open = open + 1;
            } else if (t.status().name().equals("IN_PROGRESS")) {
                inProgress = inProgress + 1;
            } else if (t.status().name().equals("RESOLVED")) {
                resolved = resolved + 1;
            } else if (t.status().name().equals("CLOSED")) {
                closed = closed + 1;
            }
            if (t.priority().name().equals("LOW")) {
                low++;
            } else if (t.priority().name().equals("MEDIUM")) {
                medium++;
            } else if (t.priority().name().equals("HIGH")) {
                high++;
            } else {
                critical++;
            }
            if (sla.isBreached(t)) {
                breached++;
                String a = t.assignee() == null ? "(unassigned)" : t.assignee();
                if (breachedByAssignee.containsKey(a)) {
                    breachedByAssignee.put(a, breachedByAssignee.get(a) + 1);
                } else {
                    breachedByAssignee.put(a, 1);
                }
            }
            String a2 = t.assignee() == null ? "(unassigned)" : t.assignee();
            if (byAssignee.containsKey(a2)) {
                byAssignee.put(a2, byAssignee.get(a2) + 1);
            } else {
                byAssignee.put(a2, 1);
            }
            if (t.resolvedAt() != null) {
                totalMinutes = totalMinutes + Duration.between(t.createdAt(), t.resolvedAt()).toMinutes();
                resolvedCount++;
            }
        }
        long avg = resolvedCount == 0 ? 0 : totalMinutes / resolvedCount;
        List<String> names = new ArrayList<>(byAssignee.keySet());
        java.util.Collections.sort(names);
        if (format != null && format.equalsIgnoreCase("csv")) {
            StringBuilder sb = new StringBuilder();
            sb.append("metric,value\n");
            sb.append("total," + all.size() + "\n");
            sb.append("open," + open + "\n");
            sb.append("in_progress," + inProgress + "\n");
            sb.append("resolved," + resolved + "\n");
            sb.append("closed," + closed + "\n");
            sb.append("priority_low," + low + "\n");
            sb.append("priority_medium," + medium + "\n");
            sb.append("priority_high," + high + "\n");
            sb.append("priority_critical," + critical + "\n");
            sb.append("sla_breached," + breached + "\n");
            sb.append("avg_resolution_minutes," + avg + "\n");
            for (int j = 0; j < names.size(); j++) {
                String n = names.get(j);
                int b = breachedByAssignee.containsKey(n) ? breachedByAssignee.get(n) : 0;
                sb.append("assignee:" + n + "," + byAssignee.get(n) + "/" + b + "\n");
            }
            return sb.toString();
        } else {
            StringBuilder sb = new StringBuilder();
            sb.append("TICKETFLOW REPORT\n");
            sb.append("=================\n");
            sb.append("Total: " + all.size() + "\n");
            sb.append("By status: open=" + open + ", in progress=" + inProgress + ", resolved=" + resolved
                    + ", closed=" + closed + "\n");
            sb.append("By priority: low=" + low + ", medium=" + medium + ", high=" + high + ", critical=" + critical
                    + "\n");
            sb.append("SLA breached: " + breached + "\n");
            if (resolvedCount > 0) {
                long h = avg / 60;
                long m = avg % 60;
                sb.append("Average resolution time: " + h + " h " + m + " min\n");
            } else {
                sb.append("Average resolution time: n/a\n");
            }
            sb.append("By assignee:\n");
            for (int j = 0; j < names.size(); j++) {
                String n = names.get(j);
                int b = breachedByAssignee.containsKey(n) ? breachedByAssignee.get(n) : 0;
                sb.append("  - " + n + ": " + byAssignee.get(n) + " tickets, " + b + " with SLA breached\n");
            }
            return sb.toString();
        }
    }
}
