package org.gui.helpdesk.config;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;
import org.gui.helpdesk.domain.Category;
import org.gui.helpdesk.domain.Department;
import org.gui.helpdesk.domain.Ticket;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.domain.enums.TicketPriority;
import org.gui.helpdesk.domain.enums.TicketStatus;
import org.gui.helpdesk.domain.enums.UserRole;
import org.gui.helpdesk.repository.CategoryRepository;
import org.gui.helpdesk.repository.DepartmentRepository;
import org.gui.helpdesk.repository.TicketRepository;
import org.gui.helpdesk.repository.UserRepository;
import org.gui.helpdesk.security.PasswordService;

@Singleton
@Startup
public class DataSeeder {

    private static final Logger LOG = Logger.getLogger(DataSeeder.class.getName());

    @EJB
    private UserRepository userRepository;

    @EJB
    private DepartmentRepository departmentRepository;

    @EJB
    private CategoryRepository categoryRepository;

    @EJB
    private TicketRepository ticketRepository;

    @Inject
    private PasswordService passwordService;

    @PostConstruct
    void seed() {
        if (userRepository.count() > 0) {
            LOG.info("Database already has users, skipping seed");
            return;
        }

        Department techSupport = department("Technical Support");
        Department billing = department("Billing");

        category("Login Problem", techSupport);
        category("Hardware Request", techSupport);
        category("Payment Issue", billing);

        user("System Admin", "admin@example.com", "admin123",
                Set.of(UserRole.ADMIN), Set.of());
        User agent = user("Anna Agent", "agent@example.com", "agent123",
                Set.of(UserRole.AGENT), Set.of(techSupport, billing));
        user("Bob Billing", "bob@example.com", "bob123",
                Set.of(UserRole.AGENT), Set.of(billing)); // single-department agent

        User customer = user("Carl Customer", "customer@example.com", "customer123",
                Set.of(UserRole.CUSTOMER), Set.of());

        seedSampleTickets(customer, agent);

        LOG.info("Seeded 2 departments, 3 categories, 3 users and 12 sample tickets");
    }

    /** Enough tickets to exercise the list filters and a second page. */
    private void seedSampleTickets(User customer, User agent) {
        List<Category> categories = categoryRepository.findActiveCategories();
        TicketPriority[] priorities = TicketPriority.values();

        for (int i = 1; i <= 12; i++) {
            Category category = categories.get(i % categories.size());

            Ticket ticket = new Ticket();
            ticket.setTicketNumber(UUID.randomUUID().toString());
            ticket.setTitle("Sample ticket " + i + " - " + category.getName());
            ticket.setDescription("Seeded sample ticket number " + i
                    + " in category " + category.getName() + ".");
            ticket.setPriority(priorities[i % priorities.length]);
            ticket.setCreator(customer);
            ticket.setCategory(category);
            ticket.setDepartment(category.getDepartment());

            // a few assigned / resolved so status filters show variety
            if (i == 1) {
                ticket.setStatus(TicketStatus.WAITING_FOR_CUSTOMER); // for the comment ping-pong
            } else if (i % 4 == 0) {
                ticket.setAssignedAgent(agent);
                ticket.setStatus(TicketStatus.ASSIGNED);
            } else if (i % 5 == 0) {
                ticket.setStatus(TicketStatus.RESOLVED);
                ticket.setResolvedAt(java.time.LocalDateTime.now());
            } else {
                ticket.setStatus(TicketStatus.OPEN);
            }
            ticketRepository.save(ticket);
        }
    }

    private Department department(String name) {
        Department department = new Department();
        department.setName(name);
        return departmentRepository.save(department);
    }

    private Category category(String name, Department department) {
        Category category = new Category();
        category.setName(name);
        category.setDepartment(department);
        return categoryRepository.save(category);
    }

    private User user(String fullName, String email, String plainPassword,
                      Set<UserRole> roles, Set<Department> departments) {
        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(passwordService.hash(plainPassword));
        user.getRoles().addAll(roles);
        user.getDepartments().addAll(departments);
        return userRepository.save(user);
    }
}
