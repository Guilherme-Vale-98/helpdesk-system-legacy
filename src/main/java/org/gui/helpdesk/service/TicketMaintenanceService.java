package org.gui.helpdesk.service;

public interface TicketMaintenanceService {

    /** Closes RESOLVED tickets whose resolvedAt is older than the given days. Returns how many. */
    int closeResolvedTicketsOlderThan(int days);

    /**
     * Writes a TICKET_NEEDS_ATTENTION audit entry for URGENT, still-open
     * tickets with no update for the given hours. Returns how many.
     */
    int flagStaleUrgentTickets(int hoursWithoutUpdate);
}
