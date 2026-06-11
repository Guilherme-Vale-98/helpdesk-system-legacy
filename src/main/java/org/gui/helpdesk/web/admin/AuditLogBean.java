package org.gui.helpdesk.web.admin;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.util.List;
import org.gui.helpdesk.domain.AuditLog;
import org.gui.helpdesk.exception.AccessDeniedException;
import org.gui.helpdesk.security.UserSession;
import org.gui.helpdesk.service.AuditService;

@Named
@RequestScoped
public class AuditLogBean {

    private static final int MAX_ENTRIES = 100;

    private List<AuditLog> logs;

    @EJB
    private AuditService auditService;

    @Inject
    private UserSession userSession;

    @PostConstruct
    void init() {
        try {
            logs = auditService.findRecent(MAX_ENTRIES, userSession.getCurrentUser());
        } catch (AccessDeniedException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
        }
    }

    public List<AuditLog> getLogs() {
        return logs;
    }

    public int getMaxEntries() {
        return MAX_ENTRIES;
    }
}
