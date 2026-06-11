package org.gui.helpdesk.repository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.gui.helpdesk.domain.AuditLog;

@Stateless
public class AuditLogRepository {

    @PersistenceContext
    private EntityManager em;

    public List<AuditLog> findRecent(int maxResults) {
        return em.createQuery(
                        "SELECT a FROM AuditLog a LEFT JOIN FETCH a.actor ORDER BY a.createdAt DESC",
                        AuditLog.class)
                .setMaxResults(maxResults)
                .getResultList();
    }

    public AuditLog save(AuditLog auditLog) {
        em.persist(auditLog);
        return auditLog;
    }
}
