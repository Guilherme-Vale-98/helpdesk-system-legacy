package org.gui.helpdesk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.io.Serializable;

public class AddCommentCommand implements Serializable {

    /** Set by the backing bean from the view parameter, not by the form. */
    private Long ticketId;

    @NotBlank(message = "Comment cannot be empty")
    @Size(max = 4000, message = "Comment must be at most 4000 characters")
    private String body;

    public Long getTicketId() {
        return ticketId;
    }

    public void setTicketId(Long ticketId) {
        this.ticketId = ticketId;
    }

    public String getBody() {
        return body;
    }

    public void setBody(String body) {
        this.body = body;
    }
}
