package org.gui.helpdesk.web.ticket;

import java.util.List;
import java.util.Map;
import org.gui.helpdesk.domain.Ticket;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.dto.TicketSearchCriteria;
import org.gui.helpdesk.service.TicketService;
import org.primefaces.model.FilterMeta;
import org.primefaces.model.LazyDataModel;
import org.primefaces.model.SortMeta;
import org.primefaces.model.SortOrder;

/**
 * Adapter between p:dataTable's lazy loading and our existing
 * TicketService/TicketSearchCriteria. PrimeFaces asks for one page at a
 * time (first/pageSize/sort); we translate that into the criteria the
 * service already understands — services and repositories are untouched.
 */
public class TicketLazyDataModel extends LazyDataModel<Ticket> {

    private final TicketService ticketService;
    private final TicketSearchCriteria criteria;
    private final User currentUser;

    public TicketLazyDataModel(TicketService ticketService, TicketSearchCriteria criteria,
                               User currentUser) {
        this.ticketService = ticketService;
        this.criteria = criteria;
        this.currentUser = currentUser;
    }

    @Override
    public int count(Map<String, FilterMeta> filterBy) {
        return (int) ticketService.countTickets(criteria, currentUser);
    }

    @Override
    public List<Ticket> load(int first, int pageSize, Map<String, SortMeta> sortBy,
                             Map<String, FilterMeta> filterBy) {
        criteria.setPage(pageSize > 0 ? first / pageSize : 0);
        criteria.setPageSize(pageSize);

        if (sortBy != null && !sortBy.isEmpty()) {
            SortMeta meta = sortBy.values().iterator().next();
            criteria.setSortField(meta.getField());          // whitelist-checked in the repository
            criteria.setSortAscending(meta.getOrder() == SortOrder.ASCENDING);
        }

        List<Ticket> page = ticketService.searchTickets(criteria, currentUser);
        setRowCount((int) ticketService.countTickets(criteria, currentUser));
        return page;
    }
}
