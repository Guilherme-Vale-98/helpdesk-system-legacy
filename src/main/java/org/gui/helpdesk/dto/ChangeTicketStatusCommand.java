package org.gui.helpdesk.dto;

import jakarta.validation.constraints.NotNull;
import java.io.Serializable;
import org.gui.helpdesk.domain.enums.TicketStatus;

public class ChangeTicketStatusCommand implements Serializable {

    private Long ticketId;

    @NotNull(message = "Choose a status")
    private TicketStatus newStatus;

    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }

    public TicketStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(TicketStatus newStatus) {
        this.newStatus = newStatus;
    }
}
