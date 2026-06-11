package org.gui.helpdesk.service;

import java.util.List;
import org.gui.helpdesk.domain.Ticket;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.dto.ChangeTicketPriorityCommand;
import org.gui.helpdesk.dto.ChangeTicketStatusCommand;
import org.gui.helpdesk.dto.CreateTicketCommand;
import org.gui.helpdesk.dto.TicketSearchCriteria;

public interface TicketService {

    Ticket createTicket(CreateTicketCommand command, User currentUser);

    Ticket getTicketForView(Long ticketId, User currentUser);

    List<Ticket> searchTickets(TicketSearchCriteria criteria, User currentUser);

    long countTickets(TicketSearchCriteria criteria, User currentUser);

    Ticket changeStatus(ChangeTicketStatusCommand command, User currentUser);

    Ticket changePriority(ChangeTicketPriorityCommand command, User currentUser);

    Ticket closeTicket(Long ticketId, User currentUser);

    Ticket reopenTicket(Long ticketId, User currentUser);
}
