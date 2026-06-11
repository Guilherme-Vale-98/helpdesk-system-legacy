package org.gui.helpdesk.web.dashboard;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.gui.helpdesk.dto.AdminDashboard;
import org.gui.helpdesk.dto.AgentDashboard;
import org.gui.helpdesk.dto.CustomerDashboard;
import org.gui.helpdesk.security.UserSession;
import org.gui.helpdesk.service.DashboardService;

@Named
@RequestScoped
public class DashboardBean {

    private CustomerDashboard customerDashboard;
    private AgentDashboard agentDashboard;
    private AdminDashboard adminDashboard;

    @EJB
    private DashboardService dashboardService;

    @Inject
    private UserSession userSession;

    @PostConstruct
    void init() {
        if (!userSession.isLoggedIn()) {
            return; // filter will redirect anyway
        }
        if (userSession.isAdmin()) {
            adminDashboard = dashboardService.getAdminDashboard(userSession.getCurrentUser());
        } else if (userSession.isAgent()) {
            agentDashboard = dashboardService.getAgentDashboard(userSession.getCurrentUser());
        } else {
            customerDashboard = dashboardService.getCustomerDashboard(userSession.getCurrentUser());
        }
    }

    public CustomerDashboard getCustomerDashboard() {
        return customerDashboard;
    }

    public AgentDashboard getAgentDashboard() {
        return agentDashboard;
    }

    public AdminDashboard getAdminDashboard() {
        return adminDashboard;
    }
}
