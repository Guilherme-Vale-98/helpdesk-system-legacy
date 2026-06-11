package org.gui.helpdesk.web;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.exception.AuthenticationException;
import org.gui.helpdesk.security.AuthenticationService;
import org.gui.helpdesk.security.UserSession;

@Named
@RequestScoped
public class LoginBean {

    private String email;
    private String password;

    @EJB
    private AuthenticationService authenticationService;

    @Inject
    private UserSession userSession;

    public String login() {
        try {
            User user = authenticationService.authenticate(email, password);
            userSession.login(user);
            return "/dashboard?faces-redirect=true";
        } catch (AuthenticationException e) {
            FacesContext.getCurrentInstance().addMessage(null,
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, e.getMessage(), null));
            return null;
        }
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
