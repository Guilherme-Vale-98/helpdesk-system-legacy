package org.gui.helpdesk.service;

import java.util.List;
import org.gui.helpdesk.domain.Ticket;
import org.gui.helpdesk.domain.User;

public interface AssignmentService {

    Ticket assignToSelf(Long ticketId, User currentUser);

    Ticket assignToAgent(Long ticketId, Long agentId, User currentUser);

    Ticket unassign(Long ticketId, User currentUser);

    List<User> findActiveAgents();
}
