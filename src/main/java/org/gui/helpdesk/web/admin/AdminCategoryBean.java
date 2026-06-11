package org.gui.helpdesk.web.admin;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.List;
import org.gui.helpdesk.domain.Category;
import org.gui.helpdesk.domain.Department;
import org.gui.helpdesk.dto.CreateCategoryCommand;
import org.gui.helpdesk.exception.AccessDeniedException;
import org.gui.helpdesk.exception.DuplicateEntityException;
import org.gui.helpdesk.exception.NotFoundException;
import org.gui.helpdesk.security.UserSession;
import org.gui.helpdesk.service.CategoryService;
import org.gui.helpdesk.service.DepartmentService;

@Named
@ViewScoped
public class AdminCategoryBean implements Serializable {

    private List<Category> categories;
    private List<Department> departments;
    private CreateCategoryCommand command = new CreateCategoryCommand();

    private Long renameCategoryId;

    @NotBlank(message = "New name is required")
    private String renameName;

    @EJB
    private CategoryService categoryService;

    @EJB
    private DepartmentService departmentService;

    @Inject
    private UserSession userSession;

    @PostConstruct
    void init() {
        try {
            categories = categoryService.findAllCategories(userSession.getCurrentUser());
            departments = departmentService.findActiveDepartments();
        } catch (AccessDeniedException e) {
            addError(e.getMessage());
        }
    }

    public String create() {
        try {
            categoryService.createCategory(command, userSession.getCurrentUser());
            return "/admin/categories?faces-redirect=true";
        } catch (DuplicateEntityException | NotFoundException | AccessDeniedException e) {
            addError(e.getMessage());
            return null;
        }
    }

    public String rename() {
        if (renameCategoryId == null) {
            addError("Choose a category to rename");
            return null;
        }
        try {
            categoryService.renameCategory(renameCategoryId, renameName,
                    userSession.getCurrentUser());
            return "/admin/categories?faces-redirect=true";
        } catch (DuplicateEntityException | NotFoundException | AccessDeniedException e) {
            addError(e.getMessage());
            return null;
        }
    }

    public String setActive(Long categoryId, boolean active) {
        try {
            categoryService.setActive(categoryId, active, userSession.getCurrentUser());
            return "/admin/categories?faces-redirect=true";
        } catch (NotFoundException | AccessDeniedException e) {
            addError(e.getMessage());
            return null;
        }
    }

    private void addError(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, message, null));
    }

    public List<Category> getCategories() {
        return categories;
    }

    public List<Department> getDepartments() {
        return departments;
    }

    public CreateCategoryCommand getCommand() {
        return command;
    }

    public Long getRenameCategoryId() {
        return renameCategoryId;
    }

    public void setRenameCategoryId(Long renameCategoryId) {
        this.renameCategoryId = renameCategoryId;
    }

    public String getRenameName() {
        return renameName;
    }

    public void setRenameName(String renameName) {
        this.renameName = renameName;
    }
}
