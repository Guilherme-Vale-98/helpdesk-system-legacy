package org.gui.helpdesk.service.impl;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;
import org.gui.helpdesk.domain.Ticket;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.domain.enums.AuditActionType;
import org.gui.helpdesk.domain.enums.TicketStatus;
import org.gui.helpdesk.domain.enums.UserRole;
import org.gui.helpdesk.exception.BusinessRuleException;
import org.gui.helpdesk.exception.NotFoundException;
import org.gui.helpdesk.repository.TicketRepository;
import org.gui.helpdesk.repository.UserRepository;
import org.gui.helpdesk.security.SecurityService;
import org.gui.helpdesk.service.AssignmentService;
import org.gui.helpdesk.service.AuditService;

@Stateless
public class AssignmentServiceBean implements AssignmentService {

    @EJB
    private TicketRepository ticketRepository;

    @EJB
    private UserRepository userRepository;

    @EJB
    private AuditService auditService;

    @Inject
    private SecurityService securityService;

    @Override
    public Ticket assignToSelf(Long ticketId, User currentUser) {
        User user = reload(currentUser);
        Ticket ticket = loadAssignable(ticketId);
        securityService.requireCanAssignTicket(user, ticket);
        return doAssign(ticket, user, user);
    }

    @Override
    public Ticket assignToAgent(Long ticketId, Long agentId, User currentUser) {
        User user = reload(currentUser);
        Ticket ticket = loadAssignable(ticketId);
        securityService.requireCanAssignTicket(user, ticket);

        User target = userRepository.findById(agentId)
                .orElseThrow(() -> new NotFoundException("Agent not found"));
        if (!target.isActive() || !target.hasRole(UserRole.AGENT)) {
            throw new BusinessRuleException("The chosen user is not an active agent");
        }
        // a non-admin may only hand tickets to agents of the ticket's department
        if (!securityService.isAdmin(user)) {
            boolean targetInDepartment = target.getDepartments().stream()
                    .anyMatch(d -> d.getId().equals(ticket.getDepartment().getId()));
            if (!targetInDepartment) {
                throw new BusinessRuleException(
                        "That agent does not belong to the ticket's department");
            }
        }
        return doAssign(ticket, target, user);
    }

    @Override
    public Ticket unassign(Long ticketId, User currentUser) {
        User user = reload(currentUser);
        Ticket ticket = loadAssignable(ticketId);
        securityService.requireCanAssignTicket(user, ticket);

        if (ticket.getAssignedAgent() == null) {
            throw new BusinessRuleException("The ticket is not assigned");
        }
        String previousName = ticket.getAssignedAgent().getFullName();
        ticket.setAssignedAgent(null);
        if (ticket.getStatus() == TicketStatus.ASSIGNED) {
            ticket.setStatus(TicketStatus.OPEN);
        }
        ticket.touch();

        auditService.record(AuditActionType.TICKET_UNASSIGNED, user, "Ticket", ticket.getId(),
                "Ticket " + ticket.getTicketNumber() + " unassigned (was " + previousName + ")");
        return ticket;
    }

    @Override
    public List<User> findActiveAgents() {
        return userRepository.findActiveAgents();
    }

    private Ticket doAssign(Ticket ticket, User target, User actor) {
        User previous = ticket.getAssignedAgent();
        if (previous != null && previous.getId().equals(target.getId())) {
            throw new BusinessRuleException("The ticket is already assigned to " + target.getFullName());
        }
        ticket.setAssignedAgent(target);
        if (ticket.getStatus() == TicketStatus.OPEN) {
            ticket.setStatus(TicketStatus.ASSIGNED);
        }
        ticket.touch();

        AuditActionType type = previous == null
                ? AuditActionType.TICKET_ASSIGNED
                : AuditActionType.TICKET_REASSIGNED;
        String summary = previous == null
                ? "Ticket " + ticket.getTicketNumber() + " assigned to " + target.getFullName()
                : "Ticket " + ticket.getTicketNumber() + " reassigned from "
                        + previous.getFullName() + " to " + target.getFullName();
        auditService.record(type, actor, "Ticket", ticket.getId(), summary);
        return ticket;
    }

    private Ticket loadAssignable(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new BusinessRuleException("Closed tickets cannot be assigned");
        }
        return ticket;
    }

    private User reload(User currentUser) {
        return userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
