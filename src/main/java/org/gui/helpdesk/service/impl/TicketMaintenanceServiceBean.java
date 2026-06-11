package org.gui.helpdesk.service.impl;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import java.time.LocalDateTime;
import java.util.List;
import org.gui.helpdesk.domain.Ticket;
import org.gui.helpdesk.domain.enums.AuditActionType;
import org.gui.helpdesk.domain.enums.TicketStatus;
import org.gui.helpdesk.repository.TicketRepository;
import org.gui.helpdesk.service.AuditService;
import org.gui.helpdesk.service.TicketMaintenanceService;

@Stateless
public class TicketMaintenanceServiceBean implements TicketMaintenanceService {

    @EJB
    private TicketRepository ticketRepository;

    @EJB
    private AuditService auditService;

    @Override
    public int closeResolvedTicketsOlderThan(int days) {
        LocalDateTime cutoff = LocalDateTime.now().minusDays(days);
        List<Ticket> tickets = ticketRepository.findResolvedBefore(cutoff);

        for (Ticket ticket : tickets) {
            ticket.setStatus(TicketStatus.CLOSED);
            ticket.setClosedAt(LocalDateTime.now());
            ticket.touch();
            // actor null = the system itself (audit page renders it as "system")
            auditService.record(AuditActionType.TICKET_CLOSED, null, "Ticket", ticket.getId(),
                    "Ticket " + ticket.getTicketNumber() + " auto-closed: resolved more than "
                            + days + " days ago");
        }
        return tickets.size();
    }

    @Override
    public int flagStaleUrgentTickets(int hoursWithoutUpdate) {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(hoursWithoutUpdate);
        List<Ticket> tickets = ticketRepository.findStaleUrgent(cutoff);

        for (Ticket ticket : tickets) {
            // touching bumps updatedAt, so the same ticket is not re-flagged
            // every run — it becomes stale again only after another quiet period
            ticket.touch();
            auditService.record(AuditActionType.TICKET_NEEDS_ATTENTION, null, "Ticket",
                    ticket.getId(), "Ticket " + ticket.getTicketNumber()
                            + " is URGENT with no activity for over " + hoursWithoutUpdate + " hours");
        }
        return tickets.size();
    }
}
