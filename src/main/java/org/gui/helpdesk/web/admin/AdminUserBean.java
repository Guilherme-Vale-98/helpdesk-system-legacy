package org.gui.helpdesk.web.admin;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.EJB;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import java.io.Serializable;
import java.util.List;
import org.gui.helpdesk.domain.Department;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.domain.enums.UserRole;
import org.gui.helpdesk.dto.CreateUserCommand;
import org.gui.helpdesk.exception.AccessDeniedException;
import org.gui.helpdesk.exception.BusinessRuleException;
import org.gui.helpdesk.exception.DuplicateEntityException;
import org.gui.helpdesk.exception.NotFoundException;
import org.gui.helpdesk.security.UserSession;
import org.gui.helpdesk.service.DepartmentService;
import org.gui.helpdesk.service.UserService;

@Named
@ViewScoped
public class AdminUserBean implements Serializable {

    private List<User> users;
    private List<Department> departments;
    private CreateUserCommand command = new CreateUserCommand();

    @EJB
    private UserService userService;

    @EJB
    private DepartmentService departmentService;

    @Inject
    private UserSession userSession;

    @PostConstruct
    void init() {
        try {
            users = userService.findAllUsers(userSession.getCurrentUser());
            departments = departmentService.findActiveDepartments();
        } catch (AccessDeniedException e) {
            addError(e.getMessage());
        }
    }

    public String create() {
        try {
            userService.createUser(command, userSession.getCurrentUser());
            return "/admin/users?faces-redirect=true";
        } catch (DuplicateEntityException | NotFoundException | AccessDeniedException e) {
            addError(e.getMessage());
            return null;
        }
    }

    public String deactivate(Long userId) {
        return toggle(() -> userService.deactivateUser(userId, userSession.getCurrentUser()));
    }

    public String activate(Long userId) {
        return toggle(() -> userService.activateUser(userId, userSession.getCurrentUser()));
    }

    private String toggle(Runnable serviceCall) {
        try {
            serviceCall.run();
            return "/admin/users?faces-redirect=true";
        } catch (NotFoundException | AccessDeniedException | BusinessRuleException e) {
            addError(e.getMessage());
            return null;
        }
    }

    public UserRole[] getAllRoles() {
        return UserRole.values();
    }

    private void addError(String message) {
        FacesContext.getCurrentInstance().addMessage(null,
                new FacesMessage(FacesMessage.SEVERITY_ERROR, message, null));
    }

    public List<User> getUsers() {
        return users;
    }

    public List<Department> getDepartments() {
        return departments;
    }

    public CreateUserCommand getCommand() {
        return command;
    }
}
