package org.gui.helpdesk.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;
import org.gui.helpdesk.domain.Department;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.domain.enums.AuditActionType;
import org.gui.helpdesk.dto.CreateDepartmentCommand;
import org.gui.helpdesk.exception.DuplicateEntityException;
import org.gui.helpdesk.exception.NotFoundException;
import org.gui.helpdesk.repository.DepartmentRepository;
import org.gui.helpdesk.repository.UserRepository;
import org.gui.helpdesk.security.SecurityService;

@Stateless
public class DepartmentService {

    @EJB
    private DepartmentRepository departmentRepository;

    @EJB
    private UserRepository userRepository;

    @EJB
    private AuditService auditService;

    @Inject
    private SecurityService securityService;

    public List<Department> findAllDepartments(User currentUser) {
        securityService.requireAdmin(currentUser);
        return departmentRepository.findAll();
    }

    public List<Department> findActiveDepartments() {
        return departmentRepository.findActiveDepartments();
    }

    public Department createDepartment(CreateDepartmentCommand command, User currentUser) {
        User admin = reload(currentUser);
        securityService.requireAdmin(admin);

        departmentRepository.findByName(command.getName()).ifPresent(existing -> {
            throw new DuplicateEntityException("A department with this name already exists");
        });

        Department department = new Department();
        department.setName(command.getName());
        departmentRepository.save(department);

        auditService.record(AuditActionType.DEPARTMENT_CHANGED, admin, "Department",
                department.getId(), "Department " + department.getName() + " created");
        return department;
    }

    public Department renameDepartment(Long departmentId, String newName, User currentUser) {
        User admin = reload(currentUser);
        securityService.requireAdmin(admin);

        Department department = load(departmentId);
        departmentRepository.findByName(newName)
                .filter(other -> !other.getId().equals(departmentId))
                .ifPresent(other -> {
                    throw new DuplicateEntityException("A department with this name already exists");
                });

        String oldName = department.getName();
        department.setName(newName);

        auditService.record(AuditActionType.DEPARTMENT_CHANGED, admin, "Department",
                department.getId(), "Department renamed from " + oldName + " to " + newName);
        return department;
    }

    public Department setActive(Long departmentId, boolean active, User currentUser) {
        User admin = reload(currentUser);
        securityService.requireAdmin(admin);

        Department department = load(departmentId);
        department.setActive(active);

        auditService.record(AuditActionType.DEPARTMENT_CHANGED, admin, "Department",
                department.getId(), "Department " + department.getName()
                        + (active ? " activated" : " deactivated"));
        return department;
    }

    private Department load(Long departmentId) {
        return departmentRepository.findById(departmentId)
                .orElseThrow(() -> new NotFoundException("Department not found"));
    }

    private User reload(User currentUser) {
        return userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
