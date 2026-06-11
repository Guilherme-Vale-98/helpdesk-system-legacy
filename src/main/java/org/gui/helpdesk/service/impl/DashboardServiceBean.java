package org.gui.helpdesk.service.impl;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.domain.enums.TicketPriority;
import org.gui.helpdesk.domain.enums.TicketStatus;
import org.gui.helpdesk.dto.AdminDashboard;
import org.gui.helpdesk.dto.AgentDashboard;
import org.gui.helpdesk.dto.CustomerDashboard;
import org.gui.helpdesk.exception.NotFoundException;
import org.gui.helpdesk.repository.TicketRepository;
import org.gui.helpdesk.repository.UserRepository;
import org.gui.helpdesk.security.SecurityService;
import org.gui.helpdesk.service.DashboardService;

@Stateless
public class DashboardServiceBean implements DashboardService {

    private static final int RECENT = 5;

    @EJB
    private TicketRepository ticketRepository;

    @EJB
    private UserRepository userRepository;

    @Inject
    private SecurityService securityService;

    @Override
    public CustomerDashboard getCustomerDashboard(User currentUser) {
        User user = reload(currentUser);

        CustomerDashboard dashboard = new CustomerDashboard();
        dashboard.setOpenCount(ticketRepository.countByCreatorAndStatusIn(user.getId(),
                List.of(TicketStatus.OPEN, TicketStatus.ASSIGNED,
                        TicketStatus.IN_PROGRESS, TicketStatus.WAITING_FOR_AGENT)));
        dashboard.setWaitingForMeCount(ticketRepository.countByCreatorAndStatusIn(user.getId(),
                List.of(TicketStatus.WAITING_FOR_CUSTOMER)));
        dashboard.setResolvedCount(ticketRepository.countByCreatorAndStatusIn(user.getId(),
                List.of(TicketStatus.RESOLVED)));
        dashboard.setRecentTickets(ticketRepository.findRecentByCreator(user.getId(), RECENT));
        return dashboard;
    }

    @Override
    public AgentDashboard getAgentDashboard(User currentUser) {
        User user = reload(currentUser);
        securityService.requireAgentOrAdmin(user);

        List<Long> departmentIds = user.getDepartments().stream()
                .map(d -> d.getId())
                .toList();

        AgentDashboard dashboard = new AgentDashboard();
        dashboard.setMyAssignedCount(ticketRepository.countActiveAssignedToAgent(user.getId()));
        dashboard.setMyAssignedTickets(ticketRepository.findActiveAssignedToAgent(user.getId(), RECENT));
        if (departmentIds.isEmpty()) {
            dashboard.setUnassignedCount(0);
            dashboard.setUnassignedTickets(List.of());
        } else {
            dashboard.setUnassignedCount(ticketRepository.countUnassignedByDepartments(departmentIds));
            dashboard.setUnassignedTickets(
                    ticketRepository.findUnassignedByDepartments(departmentIds, RECENT));
        }
        dashboard.setUrgentCount(
                ticketRepository.countActiveUrgentInScope(departmentIds, user.getId()));
        dashboard.setWaitingForAgentCount(ticketRepository.countByStatusInScope(
                TicketStatus.WAITING_FOR_AGENT, departmentIds, user.getId()));
        return dashboard;
    }

    @Override
    public AdminDashboard getAdminDashboard(User currentUser) {
        User user = reload(currentUser);
        securityService.requireAdmin(user);

        AdminDashboard dashboard = new AdminDashboard();
        dashboard.setTotalNotClosedCount(ticketRepository.countNotClosed());

        // zero-filled maps so every status/priority shows, even with no tickets
        Map<TicketStatus, Long> byStatus = new LinkedHashMap<>();
        for (TicketStatus status : TicketStatus.values()) {
            byStatus.put(status, 0L);
        }
        for (Object[] row : ticketRepository.countGroupedByStatus()) {
            byStatus.put((TicketStatus) row[0], (Long) row[1]);
        }
        dashboard.setTicketsByStatus(byStatus);

        Map<TicketPriority, Long> byPriority = new LinkedHashMap<>();
        for (TicketPriority priority : TicketPriority.values()) {
            byPriority.put(priority, 0L);
        }
        for (Object[] row : ticketRepository.countGroupedByPriority()) {
            byPriority.put((TicketPriority) row[0], (Long) row[1]);
        }
        dashboard.setTicketsByPriority(byPriority);

        dashboard.setRecentlyUpdatedTickets(ticketRepository.findRecentlyUpdated(RECENT));
        return dashboard;
    }

    private User reload(User currentUser) {
        return userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
