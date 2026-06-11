package org.gui.helpdesk.web.ticket;

import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import org.gui.helpdesk.domain.Ticket;
import org.gui.helpdesk.domain.TicketComment;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.domain.enums.TicketStatus;
import org.gui.helpdesk.dto.AddCommentCommand;
import org.gui.helpdesk.dto.ChangeTicketPriorityCommand;
import org.gui.helpdesk.dto.ChangeTicketStatusCommand;
import org.gui.helpdesk.exception.AccessDeniedException;
import org.gui.helpdesk.exception.BusinessRuleException;
import org.gui.helpdesk.exception.NotFoundException;
import org.gui.helpdesk.security.UserSession;
import org.gui.helpdesk.service.AssignmentService;
import org.gui.helpdesk.service.CommentService;
import org.gui.helpdesk.service.TicketService;

@Named
@ViewScoped
public class TicketDetailBean implements Serializable {

    private Long id;
    private Ticket ticket;
    private List<TicketComment> comments;
    private List<User> agents;

    private AddCommentCommand commentCommand = new AddCommentCommand();
    private ChangeTicketStatusCommand statusCommand = new ChangeTicketStatusCommand();
    private ChangeTicketPriorityCommand priorityCommand = new ChangeTicketPriorityCommand();
    private Long selectedAgentId;

    @EJB
    private TicketService ticketService;

    @EJB
    private CommentService commentService;

    @EJB
    private AssignmentService assignmentService;

    @Inject
    private UserSession userSession;

    /** Called by f:viewAction after f:viewParam has set the id. */
    public void load() {
        if (id == null) {
            addError("No ticket id given");
            return;
        }
        try {
            ticket = ticketService.getTicketForView(id, userSession.getCurrentUser());
            comments = commentService.listComments(id, userSession.getCurrentUser());
            if (userSession.isAgent() || userSession.isAdmin()) {
                agents = assignmentService.findActiveAgents();
            }
            priorityCommand.setNewPriority(ticket.getPriority());
        } catch (NotFoundException | AccessDeniedException e) {
            addError(e.getMessage());
        }
    }

    // ---- comments ----

    public String addComment() {
        commentCommand.setTicketId(id);
        return action(() -> commentService.addPublicComment(commentCommand,
                userSession.getCurrentUser()));
    }

    public String addInternalNote() {
        commentCommand.setTicketId(id);
        return action(() -> commentService.addInternalNote(commentCommand,
                userSession.getCurrentUser()));
    }

    // ---- assignment ----

    public String assignToMe() {
        return action(() -> assignmentService.assignToSelf(id, userSession.getCurrentUser()));
    }

    public String assignToAgent() {
        if (selectedAgentId == null) {
            addError("Choose an agent first");
            return null;
        }
        return action(() -> assignmentService.assignToAgent(id, selectedAgentId,
                userSession.getCurrentUser()));
    }

    public String unassign() {
        return action(() -> assignmentService.unassign(id, userSession.getCurrentUser()));
    }

    // ---- status and priority ----

    public String changeStatus() {
        statusCommand.setTicketId(id);
        return action(() -> ticketService.changeStatus(statusCommand,
                userSession.getCurrentUser()));
    }

    public String changePriority() {
        priorityCommand.setTicketId(id);
        return action(() -> ticketService.changePriority(priorityCommand,
                userSession.getCurrentUser()));
    }

    public String closeTicket() {
        return action(() -> ticketService.closeTicket(id, userSession.getCurrentUser()));
    }

    public String reopenTicket() {
        return action(() -> ticketService.reopenTicket(id, userSession.getCurrentUser()));
    }

    /** Runs a service call; on success PRG back to this view, on business failure stay and show the message. */
    private String action(Runnable serviceCall) {
        try {
            serviceCall.run();
            return "/tickets/detail?faces-redirect=true&id=" + id;
        } catch (NotFoundException | AccessDeniedException | BusinessRuleException e) {
            addError(e.getMessage());
            return null;
        }
    }

    // ---- view helpers ----

    /** Manual status targets that are legal from the current status. */
    public List<TicketStatus> getManualStatusTargets() {
        if (ticket == null) {
            return List.of();
        }
        return List.of(TicketStatus.IN_PROGRESS, TicketStatus.WAITING_FOR_CUSTOMER,
                        TicketStatus.WAITING_FOR_AGENT, TicketStatus.RESOLVED).stream()
                .filter(s -> ticket.getStatus().canTransitionTo(s))
                .toList();
    }

    public org.gui.helpdesk.domain.enums.TicketPriority[] getPriorities() {
        return org.gui.helpdesk.domain.enums.TicketPriority.values();
    }

    public boolean isCreator() {
        return ticket != null && userSession.isLoggedIn()
                && ticket.getCreator().getId().equals(userSession.getCurrentUser().getId());
    }

    public boolean isCanClose() {
        return ticket != null && ticket.getStatus() == TicketStatus.RESOLVED
                && (userSession.isAgent() || userSession.isAdmin() || isCreator());
    }

    public boolean isCanReopen() {
        if (ticket == null) {
            return false;
        }
        if (ticket.getStatus() == TicketStatus.RESOLVED) {
            return userSession.isAgent() || userSession.isAdmin() || isCreator();
        }
        return ticket.getStatus() == TicketStatus.CLOSED && userSession.isAdmin();
    }

    private void addError(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, message, null));
    }

    // ---- getters/setters ----

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public List<TicketComment> getComments() {
        return comments;
    }

    public List<User> getAgents() {
        return agents;
    }

    public AddCommentCommand getCommentCommand() {
        return commentCommand;
    }

    public ChangeTicketStatusCommand getStatusCommand() {
        return statusCommand;
    }

    public ChangeTicketPriorityCommand getPriorityCommand() {
        return priorityCommand;
    }

    public Long getSelectedAgentId() {
        return selectedAgentId;
    }

    public void setSelectedAgentId(Long selectedAgentId) {
        this.selectedAgentId = selectedAgentId;
    }
}
