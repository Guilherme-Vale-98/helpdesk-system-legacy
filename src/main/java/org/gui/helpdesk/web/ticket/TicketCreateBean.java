package org.gui.helpdesk.web.ticket;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import org.gui.helpdesk.domain.Category;
import org.gui.helpdesk.domain.Ticket;
import org.gui.helpdesk.domain.enums.TicketPriority;
import org.gui.helpdesk.dto.CreateTicketCommand;
import org.gui.helpdesk.exception.BusinessRuleException;
import org.gui.helpdesk.exception.NotFoundException;
import org.gui.helpdesk.security.UserSession;
import org.gui.helpdesk.service.CategoryService;
import org.gui.helpdesk.service.TicketService;

@Named
@ViewScoped
public class TicketCreateBean implements Serializable {

    private CreateTicketCommand command = new CreateTicketCommand();
    private List<Category> categories;

    @EJB
    private TicketService ticketService;

    @EJB
    private CategoryService categoryService;

    @Inject
    private UserSession userSession;

    @PostConstruct
    void init() {
        categories = categoryService.findActiveCategories();
        command.setPriority(TicketPriority.NORMAL);
    }

    public String create() {
        try {
            Ticket ticket = ticketService.createTicket(command, userSession.getCurrentUser());
            return "/tickets/detail?faces-redirect=true&id=" + ticket.getId();
        } catch (NotFoundException | BusinessRuleException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
            return null;
        }
    }

    public TicketPriority[] getPriorities() {
        return TicketPriority.values();
    }

    public CreateTicketCommand getCommand() {
        return command;
    }

    public List<Category> getCategories() {
        return categories;
    }
}
