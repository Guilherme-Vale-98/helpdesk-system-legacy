package org.gui.helpdesk.web.ticket;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import org.gui.helpdesk.domain.enums.TicketPriority;
import org.gui.helpdesk.domain.enums.TicketStatus;
import org.gui.helpdesk.dto.TicketSearchCriteria;
import org.gui.helpdesk.security.UserSession;
import org.gui.helpdesk.service.TicketService;
import org.primefaces.component.datatable.DataTable;

@Named
@ViewScoped
public class TicketListBean implements Serializable {

    private final TicketSearchCriteria criteria = new TicketSearchCriteria();
    private TicketLazyDataModel lazyModel;

    @EJB
    private TicketService ticketService;

    @Inject
    private UserSession userSession;

    @PostConstruct
    void init() {
        lazyModel = new TicketLazyDataModel(ticketService, criteria,
                userSession.getCurrentUser());
    }

    /** Search button: new filters mean back to the first page. */
    public void search() {
        DataTable table = (DataTable) FacesContext.getCurrentInstance()
                .getViewRoot().findComponent("searchForm:ticketTable");
        if (table != null) {
            table.setFirst(0);
        }
    }

    public TicketStatus[] getStatuses() {
        return TicketStatus.values();
    }

    public TicketPriority[] getPriorities() {
        return TicketPriority.values();
    }

    public TicketSearchCriteria getCriteria() {
        return criteria;
    }

    public TicketLazyDataModel getLazyModel() {
        return lazyModel;
    }
}
