package org.gui.helpdesk.dto;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import org.gui.helpdesk.domain.enums.TicketPriority;

public class ChangeTicketPriorityCommand implements Serializable {

    private Long ticketId;

    @NotNull(message = "Choose a priority")
    private TicketPriority newPriority;

    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }

    public TicketPriority getNewPriority() {
        return newPriority;
    }

    public void setNewPriority(TicketPriority newPriority) {
        this.newPriority = newPriority;
    }
}
