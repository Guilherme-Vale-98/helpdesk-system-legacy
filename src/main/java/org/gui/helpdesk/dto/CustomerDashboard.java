package org.gui.helpdesk.dto;

import java.io.Serializable;
import java.util.List;
import org.gui.helpdesk.domain.Ticket;

public class CustomerDashboard implements Serializable {

    private long openCount;          // OPEN/ASSIGNED/IN_PROGRESS/WAITING_FOR_AGENT
    private long waitingForMeCount;  // WAITING_FOR_CUSTOMER — needs my reply
    private long resolvedCount;
    private List<Ticket> recentTickets;

    public long getOpenCount() {
        return openCount;
    }

    public void setOpenCount(long openCount) {
        this.openCount = openCount;
    }

    public long getWaitingForMeCount() {
        return waitingForMeCount;
    }

    public void setWaitingForMeCount(long waitingForMeCount) {
        this.waitingForMeCount = waitingForMeCount;
    }

    public long getResolvedCount() {
        return resolvedCount;
    }

    public void setResolvedCount(long resolvedCount) {
        this.resolvedCount = resolvedCount;
    }

    public List<Ticket> getRecentTickets() {
        return recentTickets;
    }

    public void setRecentTickets(List<Ticket> recentTickets) {
        this.recentTickets = recentTickets;
    }
}
