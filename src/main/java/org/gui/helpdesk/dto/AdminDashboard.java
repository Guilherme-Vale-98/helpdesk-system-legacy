package org.gui.helpdesk.dto;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import org.gui.helpdesk.domain.Ticket;
import org.gui.helpdesk.domain.enums.TicketPriority;
import org.gui.helpdesk.domain.enums.TicketStatus;

public class AdminDashboard implements Serializable {

    private long totalNotClosedCount;
    private Map<TicketStatus, Long> ticketsByStatus;
    private Map<TicketPriority, Long> ticketsByPriority;
    private List<Ticket> recentlyUpdatedTickets;

    public long getTotalNotClosedCount() {
        return totalNotClosedCount;
    }

    public void setTotalNotClosedCount(long totalNotClosedCount) {
        this.totalNotClosedCount = totalNotClosedCount;
    }

    public Map<TicketStatus, Long> getTicketsByStatus() {
        return ticketsByStatus;
    }

    public void setTicketsByStatus(Map<TicketStatus, Long> ticketsByStatus) {
        this.ticketsByStatus = ticketsByStatus;
    }

    public Map<TicketPriority, Long> getTicketsByPriority() {
        return ticketsByPriority;
    }

    public void setTicketsByPriority(Map<TicketPriority, Long> ticketsByPriority) {
        this.ticketsByPriority = ticketsByPriority;
    }

    public List<Ticket> getRecentlyUpdatedTickets() {
        return recentlyUpdatedTickets;
    }

    public void setRecentlyUpdatedTickets(List<Ticket> recentlyUpdatedTickets) {
        this.recentlyUpdatedTickets = recentlyUpdatedTickets;
    }
}
