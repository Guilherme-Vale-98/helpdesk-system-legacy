package org.gui.helpdesk.repository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.gui.helpdesk.domain.Ticket;
import org.gui.helpdesk.domain.TicketComment;
import org.gui.helpdesk.domain.enums.CommentVisibility;

@Stateless
public class TicketCommentRepository {

    @PersistenceContext
    private EntityManager em;

    public List<TicketComment> findByTicket(Ticket ticket) {
        return em.createQuery(
                        "SELECT c FROM TicketComment c JOIN FETCH c.author "
                                + "WHERE c.ticket = :ticket ORDER BY c.createdAt ASC",
                        TicketComment.class)
                .setParameter("ticket", ticket)
                .getResultList();
    }

    public List<TicketComment> findPublicByTicket(Ticket ticket) {
        return em.createQuery(
                        "SELECT c FROM TicketComment c JOIN FETCH c.author "
                                + "WHERE c.ticket = :ticket AND c.visibility = :visibility "
                                + "ORDER BY c.createdAt ASC",
                        TicketComment.class)
                .setParameter("ticket", ticket)
                .setParameter("visibility", CommentVisibility.PUBLIC)
                .getResultList();
    }

    public TicketComment save(TicketComment comment) {
        if (comment.getId() == null) {
            em.persist(comment);
            return comment;
        }
        return em.merge(comment);
    }
}
