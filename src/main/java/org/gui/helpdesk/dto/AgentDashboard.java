package org.gui.helpdesk.dto;

import java.io.Serializable;
import java.util.List;
import org.gui.helpdesk.domain.Ticket;

public class AgentDashboard implements Serializable {

    private long myAssignedCount;
    private List<Ticket> myAssignedTickets;
    private long unassignedCount;          // in my departments, still actionable
    private List<Ticket> unassignedTickets;
    private long urgentCount;              // URGENT and not resolved/closed, in my scope
    private long waitingForAgentCount;     // tickets waiting on staff, in my scope

    public long getMyAssignedCount() {
        return myAssignedCount;
    }

    public void setMyAssignedCount(long myAssignedCount) {
        this.myAssignedCount = myAssignedCount;
    }

    public List<Ticket> getMyAssignedTickets() {
        return myAssignedTickets;
    }

    public void setMyAssignedTickets(List<Ticket> myAssignedTickets) {
        this.myAssignedTickets = myAssignedTickets;
    }

    public long getUnassignedCount() {
        return unassignedCount;
    }

    public void setUnassignedCount(long unassignedCount) {
        this.unassignedCount = unassignedCount;
    }

    public List<Ticket> getUnassignedTickets() {
        return unassignedTickets;
    }

    public void setUnassignedTickets(List<Ticket> unassignedTickets) {
        this.unassignedTickets = unassignedTickets;
    }

    public long getUrgentCount() {
        return urgentCount;
    }

    public void setUrgentCount(long urgentCount) {
        this.urgentCount = urgentCount;
    }

    public long getWaitingForAgentCount() {
        return waitingForAgentCount;
    }

    public void setWaitingForAgentCount(long waitingForAgentCount) {
        this.waitingForAgentCount = waitingForAgentCount;
    }
}
