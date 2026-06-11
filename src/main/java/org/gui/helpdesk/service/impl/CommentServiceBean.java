package org.gui.helpdesk.service.impl;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;
import org.gui.helpdesk.domain.Ticket;
import org.gui.helpdesk.domain.TicketComment;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.domain.enums.AuditActionType;
import org.gui.helpdesk.domain.enums.CommentVisibility;
import org.gui.helpdesk.domain.enums.TicketStatus;
import org.gui.helpdesk.dto.AddCommentCommand;
import org.gui.helpdesk.exception.AccessDeniedException;
import org.gui.helpdesk.exception.BusinessRuleException;
import org.gui.helpdesk.exception.NotFoundException;
import org.gui.helpdesk.repository.TicketCommentRepository;
import org.gui.helpdesk.repository.TicketRepository;
import org.gui.helpdesk.repository.UserRepository;
import org.gui.helpdesk.security.SecurityService;
import org.gui.helpdesk.service.AuditService;
import org.gui.helpdesk.service.CommentService;

@Stateless
public class CommentServiceBean implements CommentService {

    @EJB
    private TicketRepository ticketRepository;

    @EJB
    private TicketCommentRepository commentRepository;

    @EJB
    private UserRepository userRepository;

    @EJB
    private AuditService auditService;

    @Inject
    private SecurityService securityService;

    @Override
    public TicketComment addPublicComment(AddCommentCommand command, User currentUser) {
        User author = reload(currentUser);
        Ticket ticket = loadOpenForCommenting(command.getTicketId());
        requireCanComment(ticket, author);

        TicketComment comment = newComment(ticket, author, command.getBody(), CommentVisibility.PUBLIC);

        // the waiting ping-pong: a reply hands the ball to the other side.
        // ticket is MANAGED here — dirty checking persists these changes at
        // commit, no save() call needed.
        if (isStaff(author) && ticket.getStatus() == TicketStatus.WAITING_FOR_AGENT) {
            ticket.setStatus(TicketStatus.WAITING_FOR_CUSTOMER);
        } else if (isCreator(ticket, author) && ticket.getStatus() == TicketStatus.WAITING_FOR_CUSTOMER) {
            ticket.setStatus(TicketStatus.WAITING_FOR_AGENT);
        }
        ticket.touch();

        auditService.record(AuditActionType.COMMENT_ADDED, author, "Ticket", ticket.getId(),
                "Comment added to ticket " + ticket.getTicketNumber());
        return comment;
    }

    @Override
    public TicketComment addInternalNote(AddCommentCommand command, User currentUser) {
        User author = reload(currentUser);
        if (!isStaff(author)) {
            throw new AccessDeniedException("Only agents and admins can add internal notes");
        }
        Ticket ticket = loadOpenForCommenting(command.getTicketId());

        TicketComment note = newComment(ticket, author, command.getBody(), CommentVisibility.INTERNAL);
        ticket.touch();

        auditService.record(AuditActionType.INTERNAL_NOTE_ADDED, author, "Ticket", ticket.getId(),
                "Internal note added to ticket " + ticket.getTicketNumber());
        return note;
    }

    @Override
    public List<TicketComment> listComments(Long ticketId, User currentUser) {
        User user = reload(currentUser);
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));

        if (isStaff(user)) {
            return commentRepository.findByTicket(ticket);
        }
        if (isCreator(ticket, user)) {
            return commentRepository.findPublicByTicket(ticket);
        }
        throw new AccessDeniedException("You are not allowed to view this ticket's comments");
    }

    private TicketComment newComment(Ticket ticket, User author, String body,
                                     CommentVisibility visibility) {
        TicketComment comment = new TicketComment();
        comment.setTicket(ticket);
        comment.setAuthor(author);
        comment.setBody(body);
        comment.setVisibility(visibility);
        return commentRepository.save(comment);
    }

    private Ticket loadOpenForCommenting(Long ticketId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new NotFoundException("Ticket not found"));
        if (ticket.getStatus() == TicketStatus.CLOSED) {
            throw new BusinessRuleException("Closed tickets cannot receive comments");
        }
        return ticket;
    }

    private void requireCanComment(Ticket ticket, User user) {
        securityService.requireCanCommentOnTicket(user, ticket);
    }

    private boolean isStaff(User user) {
        return securityService.isStaff(user);
    }

    private boolean isCreator(Ticket ticket, User user) {
        return securityService.isCreator(user, ticket);
    }

    private User reload(User currentUser) {
        return userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
