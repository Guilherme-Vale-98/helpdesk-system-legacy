package org.gui.helpdesk.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;
import org.gui.helpdesk.domain.AuditLog;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.domain.enums.AuditActionType;
import org.gui.helpdesk.repository.AuditLogRepository;
import org.gui.helpdesk.security.SecurityService;

@Stateless
public class AuditService {

    @EJB
    private AuditLogRepository auditLogRepository;

    @Inject
    private SecurityService securityService;

    public List<AuditLog> findRecent(int maxResults, User currentUser) {
        securityService.requireAdmin(currentUser);
        return auditLogRepository.findRecent(maxResults);
    }

    public void record(AuditActionType actionType, User actor, String entityType,
                       Long entityId, String summary) {
        AuditLog log = new AuditLog();
        log.setActionType(actionType);
        log.setActor(actor);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setSummary(summary);
        auditLogRepository.save(log);
    }
}
