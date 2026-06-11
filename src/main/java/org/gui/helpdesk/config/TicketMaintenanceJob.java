package org.gui.helpdesk.config;

import jakarta.ejb.EJB;
import jakarta.ejb.Schedule;
import jakarta.ejb.Singleton;
import java.util.logging.Logger;
import org.gui.helpdesk.service.TicketMaintenanceService;

/**
 * The scheduler. It only decides WHEN; the business logic lives in
 * TicketMaintenanceService — keeping it testable without timers.
 */
@Singleton
public class TicketMaintenanceJob {

    private static final Logger LOG = Logger.getLogger(TicketMaintenanceJob.class.getName());

    private static final int AUTO_CLOSE_AFTER_DAYS = 7;
    private static final int STALE_URGENT_AFTER_HOURS = 24;

    @EJB
    private TicketMaintenanceService maintenanceService;

    /** Every day at 03:00 server time. */
    @Schedule(hour = "3", minute = "0", persistent = false, info = "auto-close-resolved")
    void autoCloseResolvedTickets() {
        int closed = maintenanceService.closeResolvedTicketsOlderThan(AUTO_CLOSE_AFTER_DAYS);
        LOG.info("Maintenance: auto-closed " + closed + " resolved ticket(s)");
    }

    /** Every hour, on the hour. */
    @Schedule(hour = "*", minute = "0", persistent = false, info = "flag-stale-urgent")
    void flagStaleUrgentTickets() {
        int flagged = maintenanceService.flagStaleUrgentTickets(STALE_URGENT_AFTER_HOURS);
        LOG.info("Maintenance: flagged " + flagged + " stale urgent ticket(s)");
    }
}
