package org.gui.helpdesk.security;

import jakarta.enterprise.context.ApplicationScoped;
import org.gui.helpdesk.domain.Ticket;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.domain.enums.UserRole;
import org.gui.helpdesk.exception.AccessDeniedException;

/**
 * Centralized permission checks, so role logic is not scattered across
 * services and pages. Pure logic on entities the caller provides — note
 * that requireCanAssignTicket reads user.departments (LAZY), so callers
 * must pass a MANAGED user, not the detached session user.
 */
@ApplicationScoped
public class SecurityService {

    public boolean isAdmin(User user) {
        return user.hasRole(UserRole.ADMIN);
    }

    public boolean isAgent(User user) {
        return user.hasRole(UserRole.AGENT);
    }

    public boolean isCustomer(User user) {
        return user.hasRole(UserRole.CUSTOMER);
    }

    public boolean isStaff(User user) {
        return isAgent(user) || isAdmin(user);
    }

    public boolean isCreator(User user, Ticket ticket) {
        return ticket.getCreator().getId().equals(user.getId());
    }

    public void requireAdmin(User user) {
        if (!isAdmin(user)) {
            throw new AccessDeniedException("Only administrators can do this");
        }
    }

    public void requireAgentOrAdmin(User user) {
        if (!isStaff(user)) {
            throw new AccessDeniedException("Only agents and administrators can do this");
        }
    }

    public void requireCanViewTicket(User user, Ticket ticket) {
        if (!isStaff(user) && !isCreator(user, ticket)) {
            throw new AccessDeniedException("You are not allowed to view this ticket");
        }
    }

    public void requireCanCommentOnTicket(User user, Ticket ticket) {
        if (!isStaff(user) && !isCreator(user, ticket)) {
            throw new AccessDeniedException("You can only comment on your own tickets");
        }
    }

    /** Admins assign anything; agents only tickets of departments they belong to. */
    public void requireCanAssignTicket(User user, Ticket ticket) {
        if (isAdmin(user)) {
            return;
        }
        if (!isAgent(user)) {
            throw new AccessDeniedException("Only agents and administrators can assign tickets");
        }
        boolean inDepartment = user.getDepartments().stream()
                .anyMatch(d -> d.getId().equals(ticket.getDepartment().getId()));
        if (!inDepartment) {
            throw new AccessDeniedException(
                    "You can only assign tickets of departments you belong to");
        }
    }
}
