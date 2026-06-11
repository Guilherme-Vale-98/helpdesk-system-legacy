package org.gui.helpdesk.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import java.util.List;
import org.gui.helpdesk.domain.Category;
import org.gui.helpdesk.domain.Department;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.domain.enums.AuditActionType;
import org.gui.helpdesk.dto.CreateCategoryCommand;
import org.gui.helpdesk.exception.DuplicateEntityException;
import org.gui.helpdesk.exception.NotFoundException;
import org.gui.helpdesk.repository.CategoryRepository;
import org.gui.helpdesk.repository.DepartmentRepository;
import org.gui.helpdesk.repository.UserRepository;
import org.gui.helpdesk.security.SecurityService;

@Stateless
public class CategoryService {

    @EJB
    private CategoryRepository categoryRepository;

    @EJB
    private DepartmentRepository departmentRepository;

    @EJB
    private UserRepository userRepository;

    @EJB
    private AuditService auditService;

    @Inject
    private SecurityService securityService;

    public List<Category> findActiveCategories() {
        return categoryRepository.findActiveCategoriesWithDepartment();
    }

    public List<Category> findAllCategories(User currentUser) {
        securityService.requireAdmin(currentUser);
        return categoryRepository.findAllWithDepartment();
    }

    public Category createCategory(CreateCategoryCommand command, User currentUser) {
        User admin = reload(currentUser);
        securityService.requireAdmin(admin);

        Department department = departmentRepository.findById(command.getDepartmentId())
                .orElseThrow(() -> new NotFoundException("Department not found"));
        categoryRepository.findByNameAndDepartment(command.getName(), department.getId())
                .ifPresent(existing -> {
                    throw new DuplicateEntityException(
                            "This department already has a category with that name");
                });

        Category category = new Category();
        category.setName(command.getName());
        category.setDepartment(department);
        categoryRepository.save(category);

        auditService.record(AuditActionType.CATEGORY_CHANGED, admin, "Category",
                category.getId(), "Category " + category.getName()
                        + " created in department " + department.getName());
        return category;
    }

    public Category renameCategory(Long categoryId, String newName, User currentUser) {
        User admin = reload(currentUser);
        securityService.requireAdmin(admin);

        Category category = load(categoryId);
        categoryRepository.findByNameAndDepartment(newName, category.getDepartment().getId())
                .filter(other -> !other.getId().equals(categoryId))
                .ifPresent(other -> {
                    throw new DuplicateEntityException(
                            "This department already has a category with that name");
                });

        String oldName = category.getName();
        category.setName(newName);

        auditService.record(AuditActionType.CATEGORY_CHANGED, admin, "Category",
                category.getId(), "Category renamed from " + oldName + " to " + newName);
        return category;
    }

    public Category setActive(Long categoryId, boolean active, User currentUser) {
        User admin = reload(currentUser);
        securityService.requireAdmin(admin);

        Category category = load(categoryId);
        category.setActive(active);

        auditService.record(AuditActionType.CATEGORY_CHANGED, admin, "Category",
                category.getId(), "Category " + category.getName()
                        + (active ? " activated" : " deactivated"));
        return category;
    }

    private Category load(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Category not found"));
    }

    private User reload(User currentUser) {
        return userRepository.findById(currentUser.getId())
                .orElseThrow(() -> new NotFoundException("User not found"));
    }
}
