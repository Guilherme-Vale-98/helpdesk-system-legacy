package org.gui.helpdesk.repository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.gui.helpdesk.domain.Ticket;
import org.gui.helpdesk.domain.enums.TicketPriority;
import org.gui.helpdesk.domain.enums.TicketStatus;
import org.gui.helpdesk.dto.TicketSearchCriteria;

@Stateless
public class TicketRepository {

    @PersistenceContext
    private EntityManager em;

    /**
     * Identifiers cannot be bound as query parameters, so the sort column is
     * resolved through this WHITELIST — user input never reaches the ORDER BY
     * clause. An unknown sortField silently falls back to createdAt.
     */
    private static final Map<String, String> SORTABLE_FIELDS = Map.of(
            "createdAt", "t.createdAt",
            "updatedAt", "t.updatedAt",
            "title", "t.title",
            "status", "t.status",
            "priority", "t.priority",
            "department", "t.department.name");

    public List<Ticket> search(TicketSearchCriteria criteria) {
        Map<String, Object> params = new HashMap<>();
        String orderColumn = SORTABLE_FIELDS.getOrDefault(criteria.getSortField(), "t.createdAt");
        String direction = criteria.isSortAscending() ? " ASC" : " DESC";
        String jpql = "SELECT t FROM Ticket t "
                + "JOIN FETCH t.creator JOIN FETCH t.category JOIN FETCH t.department "
                + "LEFT JOIN FETCH t.assignedAgent"
                + buildWhere(criteria, params)
                + " ORDER BY " + orderColumn + direction;

        TypedQuery<Ticket> query = em.createQuery(jpql, Ticket.class);
        params.forEach(query::setParameter);
        return query
                .setFirstResult(criteria.getPage() * criteria.getPageSize())
                .setMaxResults(criteria.getPageSize())
                .getResultList();
    }

    public long count(TicketSearchCriteria criteria) {
        Map<String, Object> params = new HashMap<>();
        String jpql = "SELECT COUNT(t) FROM Ticket t" + buildWhere(criteria, params);

        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        params.forEach(query::setParameter);
        return query.getSingleResult();
    }

    /**
     * Dynamic query building done safely: only FIXED JPQL fragments are
     * concatenated — every user-supplied value goes through a bound
     * parameter, never into the query string.
     */
    private String buildWhere(TicketSearchCriteria c, Map<String, Object> params) {
        StringBuilder where = new StringBuilder(" WHERE 1=1");

        // visibility scope (set by the service)
        if (c.getCreatorId() != null) {
            where.append(" AND t.creator.id = :creatorId");
            params.put("creatorId", c.getCreatorId());
        }
        if (c.getAgentId() != null) {
            if (c.getDepartmentIds() != null && !c.getDepartmentIds().isEmpty()) {
                where.append(" AND (t.department.id IN :departmentIds OR t.assignedAgent.id = :agentId)");
                params.put("departmentIds", c.getDepartmentIds());
            } else {
                where.append(" AND t.assignedAgent.id = :agentId");
            }
            params.put("agentId", c.getAgentId());
        }

        // user filters
        if (c.getStatus() != null) {
            where.append(" AND t.status = :status");
            params.put("status", c.getStatus());
        }
        if (c.getPriority() != null) {
            where.append(" AND t.priority = :priority");
            params.put("priority", c.getPriority());
        }
        if (c.getSearchText() != null && !c.getSearchText().isBlank()) {
            where.append(" AND (LOWER(t.title) LIKE :text OR t.ticketNumber LIKE :rawText)");
            params.put("text", "%" + c.getSearchText().trim().toLowerCase() + "%");
            params.put("rawText", "%" + c.getSearchText().trim() + "%");
        }
        return where.toString();
    }

    public Optional<Ticket> findById(Long id) {
        return Optional.ofNullable(em.find(Ticket.class, id));
    }

    // ---- dashboard queries ----

    private static final List<TicketStatus> FINISHED =
            List.of(TicketStatus.RESOLVED, TicketStatus.CLOSED);

    public long countByCreatorAndStatusIn(Long creatorId, Collection<TicketStatus> statuses) {
        return em.createQuery(
                        "SELECT COUNT(t) FROM Ticket t WHERE t.creator.id = :creatorId AND t.status IN :statuses",
                        Long.class)
                .setParameter("creatorId", creatorId)
                .setParameter("statuses", statuses)
                .getSingleResult();
    }

    public List<Ticket> findRecentByCreator(Long creatorId, int max) {
        return em.createQuery(
                        "SELECT t FROM Ticket t WHERE t.creator.id = :creatorId ORDER BY t.updatedAt DESC",
                        Ticket.class)
                .setParameter("creatorId", creatorId)
                .setMaxResults(max)
                .getResultList();
    }

    public List<Ticket> findActiveAssignedToAgent(Long agentId, int max) {
        return em.createQuery(
                        "SELECT t FROM Ticket t WHERE t.assignedAgent.id = :agentId "
                                + "AND t.status NOT IN :finished ORDER BY t.updatedAt DESC",
                        Ticket.class)
                .setParameter("agentId", agentId)
                .setParameter("finished", FINISHED)
                .setMaxResults(max)
                .getResultList();
    }

    public long countActiveAssignedToAgent(Long agentId) {
        return em.createQuery(
                        "SELECT COUNT(t) FROM Ticket t WHERE t.assignedAgent.id = :agentId "
                                + "AND t.status NOT IN :finished",
                        Long.class)
                .setParameter("agentId", agentId)
                .setParameter("finished", FINISHED)
                .getSingleResult();
    }

    public List<Ticket> findUnassignedByDepartments(Collection<Long> departmentIds, int max) {
        return em.createQuery(
                        "SELECT t FROM Ticket t WHERE t.assignedAgent IS NULL "
                                + "AND t.department.id IN :departmentIds "
                                + "AND t.status NOT IN :finished ORDER BY t.createdAt ASC",
                        Ticket.class)
                .setParameter("departmentIds", departmentIds)
                .setParameter("finished", FINISHED)
                .setMaxResults(max)
                .getResultList();
    }

    public long countUnassignedByDepartments(Collection<Long> departmentIds) {
        return em.createQuery(
                        "SELECT COUNT(t) FROM Ticket t WHERE t.assignedAgent IS NULL "
                                + "AND t.department.id IN :departmentIds AND t.status NOT IN :finished",
                        Long.class)
                .setParameter("departmentIds", departmentIds)
                .setParameter("finished", FINISHED)
                .getSingleResult();
    }

    /** Scope = agent's departments OR assigned to the agent; departmentIds may be null/empty. */
    public long countActiveUrgentInScope(Collection<Long> departmentIds, Long agentId) {
        return countInScope("t.priority = :priority AND t.status NOT IN :finished",
                q -> q.setParameter("priority", TicketPriority.URGENT)
                        .setParameter("finished", FINISHED),
                departmentIds, agentId);
    }

    public long countByStatusInScope(TicketStatus status, Collection<Long> departmentIds, Long agentId) {
        return countInScope("t.status = :status",
                q -> q.setParameter("status", status),
                departmentIds, agentId);
    }

    private long countInScope(String condition,
                              java.util.function.UnaryOperator<TypedQuery<Long>> binder,
                              Collection<Long> departmentIds, Long agentId) {
        boolean withDepartments = departmentIds != null && !departmentIds.isEmpty();
        String scope = withDepartments
                ? "(t.department.id IN :departmentIds OR t.assignedAgent.id = :agentId)"
                : "t.assignedAgent.id = :agentId";
        TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(t) FROM Ticket t WHERE " + condition + " AND " + scope, Long.class);
        binder.apply(query);
        if (withDepartments) {
            query.setParameter("departmentIds", departmentIds);
        }
        query.setParameter("agentId", agentId);
        return query.getSingleResult();
    }

    public List<Object[]> countGroupedByStatus() {
        return em.createQuery(
                        "SELECT t.status, COUNT(t) FROM Ticket t GROUP BY t.status", Object[].class)
                .getResultList();
    }

    public List<Object[]> countGroupedByPriority() {
        return em.createQuery(
                        "SELECT t.priority, COUNT(t) FROM Ticket t GROUP BY t.priority", Object[].class)
                .getResultList();
    }

    public List<Ticket> findRecentlyUpdated(int max) {
        return em.createQuery("SELECT t FROM Ticket t ORDER BY t.updatedAt DESC", Ticket.class)
                .setMaxResults(max)
                .getResultList();
    }

    public long countNotClosed() {
        return em.createQuery(
                        "SELECT COUNT(t) FROM Ticket t WHERE t.status <> :closed", Long.class)
                .setParameter("closed", TicketStatus.CLOSED)
                .getSingleResult();
    }

    // ---- maintenance queries ----

    public List<Ticket> findResolvedBefore(java.time.LocalDateTime cutoff) {
        return em.createQuery(
                        "SELECT t FROM Ticket t WHERE t.status = :resolved AND t.resolvedAt < :cutoff",
                        Ticket.class)
                .setParameter("resolved", TicketStatus.RESOLVED)
                .setParameter("cutoff", cutoff)
                .getResultList();
    }

    public List<Ticket> findStaleUrgent(java.time.LocalDateTime cutoff) {
        return em.createQuery(
                        "SELECT t FROM Ticket t WHERE t.priority = :urgent "
                                + "AND t.status NOT IN :finished AND t.updatedAt < :cutoff",
                        Ticket.class)
                .setParameter("urgent", TicketPriority.URGENT)
                .setParameter("finished", FINISHED)
                .setParameter("cutoff", cutoff)
                .getResultList();
    }

    public Optional<Ticket> findByIdWithDetails(Long id) {
        return em.createQuery(
                        "SELECT t FROM Ticket t "
                                + "JOIN FETCH t.creator "
                                + "JOIN FETCH t.category "
                                + "JOIN FETCH t.department "
                                + "LEFT JOIN FETCH t.assignedAgent "
                                + "WHERE t.id = :id",
                        Ticket.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst();
    }

    public Optional<Ticket> findByTicketNumber(String ticketNumber) {
        return em.createQuery("SELECT t FROM Ticket t WHERE t.ticketNumber = :number", Ticket.class)
                .setParameter("number", ticketNumber)
                .getResultStream()
                .findFirst();
    }

    public Ticket save(Ticket ticket) {
        if (ticket.getId() == null) {
            em.persist(ticket);
            return ticket;
        }
        return em.merge(ticket);
    }
}
