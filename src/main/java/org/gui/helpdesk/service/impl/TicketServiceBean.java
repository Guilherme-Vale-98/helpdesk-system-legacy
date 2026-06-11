package org.gui.helpdesk.service.impl;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.gui.helpdesk.domain.Category;
import org.gui.helpdesk.domain.Ticket;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.domain.enums.AuditActionType;
import org.gui.helpdesk.domain.enums.TicketStatus;
import org.gui.helpdesk.domain.enums.UserRole;
import org.gui.helpdesk.dto.ChangeTicketPriorityCommand;
import org.gui.helpdesk.dto.ChangeTicketStatusCommand;
import org.gui.helpdesk.dto.CreateTicketCommand;
import org.gui.helpdesk.dto.TicketSearchCriteria;
import org.gui.helpdesk.exception.BusinessRuleException;
import org.gui.helpdesk.exception.NotFoundException;
import org.gui.helpdesk.repository.CategoryRepository;
import org.gui.helpdesk.repository.TicketRepository;
import org.gui.helpdesk.repository.UserRepository;
import org.gui.helpdesk.security.SecurityService;
import org.gui.helpdesk.service.AuditService;
import org.gui.helpdesk.service.TicketService;

@Stateless
public class TicketServiceBean implements TicketService {

    @EJB
    private TicketRepository ticketRepository;

    @EJB
    private CategoryRepository categoryRepository;

    @EJB
    private UserRepository userRepository;

    @EJB
    private AuditService auditService;

    @Inject
    private SecurityService securityService;

    @Override
    public Ticket createTicket(CreateTicketCommand command, User currentUser) {
        // the session user is detached identity; reload the managed entity
        User creator = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        Category category = categoryRepository.findById(command.getCategoryId())
                .orElseThrow(() -> new NotFoundException("Category not found"));
        if (!category.isActive()) {
            throw new BusinessRuleException("This category is not available for new tickets");
        }

        Ticket ticket = new Ticket();
        ticket.setTicketNumber(UUID.randomUUID().toString());
        ticket.setTitle(command.getTitle());
        ticket.setDescription(command.getDescription());
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setPriority(command.getPriority());
        ticket.setCreator(creator);
        ticket.setCategory(category);
        ticket.setDepartment(category.getDepartment());
        ticketRepository.save(ticket);

        auditService.record(AuditActionType.TICKET_CREATED, creator, "Ticket", ticket.getId(),
                "Ticket " + ticket.getTicketNumber() + " created: " + ticket.getTitle());

        return ticket;
    }

    @Override
    public List<Ticket> searchTickets(TicketSearchCriteria criteria, User currentUser) {
        applyVisibilityScope(criteria, currentUser);
        return ticketRepository.search(criteria);
    }

    @Override
    public long countTickets(TicketSearchCriteria criteria, User currentUser) {
        applyVisibilityScope(criteria, currentUser);
        return ticketRepository.count(criteria);
    }

    /**
     * Overwrites the scope fields from the user's roles — the web layer can
     * never widen what a user is allowed to see.
     */
    private void applyVisibilityScope(TicketSearchCriteria criteria, User currentUser) {
        User user = userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new NotFoundException("User not found"));

        criteria.setCreatorId(null);
        criteria.setAgentId(null);
        criteria.setDepartmentIds(null);

        if (user.hasRole(UserRole.ADMIN)) {
            return; // sees everything
        }
        if (user.hasRole(UserRole.AGENT)) {
            criteria.setAgentId(user.getId());
            List<Long> departmentIds = user.getDepartments().stream()
                    .map(d -> d.getId())
                    .toList();
            criteria.setDepartmentIds(departmentIds.isEmpty() ? null : departmentIds);
            return;
        }
        criteria.setCreatorId(user.getId()); // customer: own tickets only
    }

    @Override
    public Ticket getTicketForView(Long ticketId, User currentUser) {
        Ticket ticket = ticketRepository.findByIdWithDetails(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));
        securityService.requireCanViewTicket(currentUser, ticket);
        return ticket;
    }

    @Override
    public Ticket changeStatus(ChangeTicketStatusCommand command, User currentUser) {
        User user = reload(currentUser);
        securityService.requireAgentOrAdmin(user);
        Ticket ticket = load(command.getTicketId());

        TicketStatus target = command.getNewStatus();
        if (target == TicketStatus.CLOSED || target == TicketStatus.OPEN
                || target == TicketStatus.ASSIGNED) {
            throw new BusinessRuleException(
                    "Use the close, reopen or assignment actions for this change");
        }
        if (!ticket.getStatus().canTransitionTo(target)) {
            throw new BusinessRuleException(
                    "Cannot change status from " + ticket.getStatus() + " to " + target);
        }

        ticket.setStatus(target);
        ticket.touch();
        if (target == TicketStatus.RESOLVED) {
            ticket.setResolvedAt(LocalDateTime.now());
            auditService.record(AuditActionType.TICKET_RESOLVED, user, "Ticket", ticket.getId(),
                    "Ticket " + ticket.getTicketNumber() + " resolved");
        } else {
            auditService.record(AuditActionType.STATUS_CHANGED, user, "Ticket", ticket.getId(),
                    "Ticket " + ticket.getTicketNumber() + " status changed to " + target);
        }
        return ticket;
    }

    @Override
    public Ticket changePriority(ChangeTicketPriorityCommand command, User currentUser) {
        User user = reload(currentUser);
        securityService.requireAgentOrAdmin(user);
        Ticket ticket = load(command.getTicketId());

        if (ticket.getStatus() == TicketStatus.CLOSED && !securityService.isAdmin(user)) {
            throw new BusinessRuleException("Closed tickets can only be changed by administrators");
        }

        var oldPriority = ticket.getPriority();
        if (oldPriority == command.getNewPriority()) {
            throw new BusinessRuleException("The ticket already has priority " + oldPriority);
        }
        ticket.setPriority(command.getNewPriority());
        ticket.touch();

        auditService.record(AuditActionType.PRIORITY_CHANGED, user, "Ticket", ticket.getId(),
                "Ticket " + ticket.getTicketNumber() + " priority changed from "
                        + oldPriority + " to " + command.getNewPriority());
        return ticket;
    }

    @Override
    public Ticket closeTicket(Long ticketId, User currentUser) {
        User user = reload(currentUser);
        Ticket ticket = load(ticketId);
        securityService.requireCanViewTicket(user, ticket); // creator or staff

        if (ticket.getStatus() != TicketStatus.RESOLVED) {
            throw new BusinessRuleException("Only resolved tickets can be closed");
        }
        ticket.setStatus(TicketStatus.CLOSED);
        ticket.setClosedAt(LocalDateTime.now());
        ticket.touch();

        auditService.record(AuditActionType.TICKET_CLOSED, user, "Ticket", ticket.getId(),
                "Ticket " + ticket.getTicketNumber() + " closed");
        return ticket;
    }

    @Override
    public Ticket reopenTicket(Long ticketId, User currentUser) {
        User user = reload(currentUser);
        Ticket ticket = load(ticketId);
        securityService.requireCanViewTicket(user, ticket);

        if (ticket.getStatus() == TicketStatus.CLOSED) {
            // closed tickets may only be modified by admins
            securityService.requireAdmin(user);
        } else if (ticket.getStatus() != TicketStatus.RESOLVED) {
            throw new BusinessRuleException("Only resolved tickets can be reopened");
        }

        ticket.setStatus(ticket.getAssignedAgent() == null
                ? TicketStatus.OPEN
                : TicketStatus.ASSIGNED);
        ticket.setResolvedAt(null);
        ticket.setClosedAt(null);
        ticket.touch();

        auditService.record(AuditActionType.TICKET_REOPENED, user, "Ticket", ticket.getId(),
                "Ticket " + ticket.getTicketNumber() + " reopened");
        return ticket;
    }

    private Ticket load(Long ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));
    }

    private User reload(User currentUser) {
        return userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
