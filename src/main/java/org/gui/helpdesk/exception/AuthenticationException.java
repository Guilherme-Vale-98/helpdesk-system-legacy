package org.gui.helpdesk.exception;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class AuthenticationException extends RuntimeException {

    public AuthenticationException(String message) {
        super(message);
    }
}
