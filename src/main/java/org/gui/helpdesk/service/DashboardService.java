package org.gui.helpdesk.service;

import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.dto.AdminDashboard;
import org.gui.helpdesk.dto.AgentDashboard;
import org.gui.helpdesk.dto.CustomerDashboard;

public interface DashboardService {

    CustomerDashboard getCustomerDashboard(User currentUser);

    AgentDashboard getAgentDashboard(User currentUser);

    AdminDashboard getAdminDashboard(User currentUser);
}
