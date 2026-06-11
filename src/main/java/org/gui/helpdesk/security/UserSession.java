package org.gui.helpdesk.security;

import jakarta.enterprise.context.SessionScoped;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Named;
import java.io.Serializable;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.domain.enums.UserRole;

@Named
@SessionScoped
public class UserSession implements Serializable {

    private User currentUser;

    public void login(User user) {
        this.currentUser = user;
    }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/login?faces-redirect=true";
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isAdmin() {
        return isLoggedIn() && currentUser.hasRole(UserRole.ADMIN);
    }

    public boolean isAgent() {
        return isLoggedIn() && currentUser.hasRole(UserRole.AGENT);
    }

    public boolean isCustomer() {
        return isLoggedIn() && currentUser.hasRole(UserRole.CUSTOMER);
    }
}
