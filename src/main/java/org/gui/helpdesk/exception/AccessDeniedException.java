package org.gui.helpdesk.exception;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class AccessDeniedException extends RuntimeException {

    public AccessDeniedException(String message) {
        super(message);
    }
}