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
import org.gui.helpdesk.domain.Department;
import org.gui.helpdesk.dto.CreateDepartmentCommand;
import org.gui.helpdesk.exception.AccessDeniedException;
import org.gui.helpdesk.exception.DuplicateEntityException;
import org.gui.helpdesk.exception.NotFoundException;
import org.gui.helpdesk.security.UserSession;
import org.gui.helpdesk.service.DepartmentService;

@Named
@ViewScoped
public class AdminDepartmentBean implements Serializable {

    private List<Department> departments;
    private CreateDepartmentCommand command = new CreateDepartmentCommand();

    private Long renameDepartmentId;

    @NotBlank(message = "New name is required")
    private String renameName;

    @EJB
    private DepartmentService departmentService;

    @Inject
    private UserSession userSession;

    @PostConstruct
    void init() {
        try {
            departments = departmentService.findAllDepartments(userSession.getCurrentUser());
        } catch (AccessDeniedException e) {
            addError(e.getMessage());
        }
    }

    public String create() {
        try {
            departmentService.createDepartment(command, userSession.getCurrentUser());
            return "/admin/departments?faces-redirect=true";
        } catch (DuplicateEntityException | AccessDeniedException e) {
            addError(e.getMessage());
            return null;
        }
    }

    public String rename() {
        if (renameDepartmentId == null) {
            addError("Choose a department to rename");
            return null;
        }
        try {
            departmentService.renameDepartment(renameDepartmentId, renameName,
                    userSession.getCurrentUser());
            return "/admin/departments?faces-redirect=true";
        } catch (DuplicateEntityException | NotFoundException | AccessDeniedException e) {
            addError(e.getMessage());
            return null;
        }
    }

    public String setActive(Long departmentId, boolean active) {
        try {
            departmentService.setActive(departmentId, active, userSession.getCurrentUser());
            return "/admin/departments?faces-redirect=true";
        } catch (NotFoundException | AccessDeniedException e) {
            addError(e.getMessage());
            return null;
        }
    }

    private void addError(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, message, null));
    }

    public List<Department> getDepartments() {
        return departments;
    }

    public CreateDepartmentCommand getCommand() {
        return command;
    }

    public Long getRenameDepartmentId() {
        return renameDepartmentId;
    }

    public void setRenameDepartmentId(Long renameDepartmentId) {
        this.renameDepartmentId = renameDepartmentId;
    }

    public String getRenameName() {
        return renameName;
    }

    public void setRenameName(String renameName) {
        this.renameName = renameName;
    }
}
