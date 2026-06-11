package org.gui.helpdesk.security;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.exception.AuthenticationException;
import org.gui.helpdesk.repository.UserRepository;

@Stateless
public class AuthenticationService {

    // one generic message for every failure: never reveal whether the
    // email exists, the password was wrong, or the account is disabled
    private static final String FAILED = "Invalid email or password";

    @EJB
    private UserRepository userRepository;

    @Inject
    private PasswordService passwordService;

    public User authenticate(String email, String password) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new AuthenticationException(FAILED));

        if (!user.isActive()) {
            throw new AuthenticationException(FAILED);
        }
        if (!passwordService.verify(password, user.getPasswordHash())) {
            throw new AuthenticationException(FAILED);
        }
        return user;
    }
}
