package org.gui.helpdesk.exception;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}