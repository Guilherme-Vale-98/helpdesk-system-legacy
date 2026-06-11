package org.gui.helpdesk.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.Arrays;
import java.util.List;
import org.gui.helpdesk.domain.Department;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.domain.enums.AuditActionType;
import org.gui.helpdesk.dto.CreateUserCommand;
import org.gui.helpdesk.exception.BusinessRuleException;
import org.gui.helpdesk.exception.DuplicateEntityException;
import org.gui.helpdesk.exception.NotFoundException;
import org.gui.helpdesk.repository.DepartmentRepository;
import org.gui.helpdesk.repository.UserRepository;
import org.gui.helpdesk.security.PasswordService;
import org.gui.helpdesk.security.SecurityService;

@Stateless
public class UserService {

    @EJB
    private UserRepository userRepository;

    @EJB
    private DepartmentRepository departmentRepository;

    @EJB
    private AuditService auditService;

    @Inject
    private SecurityService securityService;

    @Inject
    private PasswordService passwordService;

    public List<User> findAllUsers(User currentUser) {
        securityService.requireAdmin(currentUser);
        return userRepository.findAllWithDepartments();
    }

    public User createUser(CreateUserCommand command, User currentUser) {
        User admin = reload(currentUser);
        securityService.requireAdmin(admin);

        userRepository.findByEmail(command.getEmail()).ifPresent(existing -> {
            throw new DuplicateEntityException("A user with this email already exists");
        });

        User user = new User();
        user.setFullName(command.getFullName());
        user.setEmail(command.getEmail());
        user.setPasswordHash(passwordService.hash(command.getPassword()));
        user.getRoles().addAll(Arrays.asList(command.getRoles()));
        if (command.getDepartmentIds() != null) {
            for (Long departmentId : command.getDepartmentIds()) {
                Department department = departmentRepository.findById(departmentId)
                        .orElseThrow(() -> new NotFoundException("Department not found"));
                user.getDepartments().add(department);
            }
        }
        userRepository.save(user);

        auditService.record(AuditActionType.USER_CREATED, admin, "User", user.getId(),
                "User " + user.getEmail() + " created with roles " + user.getRoles());
        return user;
    }

    public User deactivateUser(Long userId, User currentUser) {
        User admin = reload(currentUser);
        securityService.requireAdmin(admin);
        if (admin.getId().equals(userId)) {
            throw new BusinessRuleException("You cannot deactivate your own account");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        user.setActive(false);

        auditService.record(AuditActionType.USER_DEACTIVATED, admin, "User", user.getId(),
                "User " + user.getEmail() + " deactivated");
        return user;
    }

    public User activateUser(Long userId, User currentUser) {
        User admin = reload(currentUser);
        securityService.requireAdmin(admin);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
        user.setActive(true);

        auditService.record(AuditActionType.USER_ACTIVATED, admin, "User", user.getId(),
                "User " + user.getEmail() + " activated");
        return user;
    }

    private User reload(User currentUser) {
        return userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
