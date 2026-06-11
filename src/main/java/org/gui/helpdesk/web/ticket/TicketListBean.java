package org.gui.helpdesk.web.ticket;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import org.gui.helpdesk.domain.Ticket;
import org.gui.helpdesk.domain.enums.TicketPriority;
import org.gui.helpdesk.domain.enums.TicketStatus;
import org.gui.helpdesk.dto.TicketSearchCriteria;
import org.gui.helpdesk.security.UserSession;
import org.gui.helpdesk.service.TicketService;

@Named
@ViewScoped
public class TicketListBean implements Serializable {

    private final TicketSearchCriteria criteria = new TicketSearchCriteria();
    private List<Ticket> tickets;
    private long totalCount;

    @EJB
    private TicketService ticketService;

    @Inject
    private UserSession userSession;

    @PostConstruct
    void init() {
        load();
    }

    /** Search button: new filters mean back to the first page. */
    public void search() {
        criteria.setPage(0);
        load();
    }

    public void nextPage() {
        if (isHasNext()) {
            criteria.setPage(criteria.getPage() + 1);
            load();
        }
    }

    public void previousPage() {
        if (isHasPrevious()) {
            criteria.setPage(criteria.getPage() - 1);
            load();
        }
    }

    private void load() {
        tickets = ticketService.searchTickets(criteria, userSession.getCurrentUser());
        totalCount = ticketService.countTickets(criteria, userSession.getCurrentUser());
    }

    /** Column header click: same column toggles direction, new column sorts ascending. */
    public void sortBy(String field) {
        if (field.equals(criteria.getSortField())) {
            criteria.setSortAscending(!criteria.isSortAscending());
        } else {
            criteria.setSortField(field);
            criteria.setSortAscending(true);
        }
        criteria.setPage(0);
        load();
    }

    /** Arrow shown next to the active sort column. */
    public String sortIndicator(String field) {
        if (!field.equals(criteria.getSortField())) {
            return "";
        }
        return criteria.isSortAscending() ? " ▲" : " ▼";
    }

    public boolean isHasNext() {
        return (long) (criteria.getPage() + 1) * criteria.getPageSize() < totalCount;
    }

    public boolean isHasPrevious() {
        return criteria.getPage() > 0;
    }

    public int getTotalPages() {
        return (int) Math.ceil((double) totalCount / criteria.getPageSize());
    }

    public int getCurrentPageNumber() {
        return criteria.getPage() + 1;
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

    public List<Ticket> getTickets() {
        return tickets;
    }

    public long getTotalCount() {
        return totalCount;
    }
}
