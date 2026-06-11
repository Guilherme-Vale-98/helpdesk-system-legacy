package org.gui.helpdesk.web;

import jakarta.faces.context.ExceptionHandler;
import jakarta.faces.context.ExceptionHandlerFactory;

/** Registered in faces-config.xml; wraps the default handler chain. */
public class ViewExpiredExceptionHandlerFactory extends ExceptionHandlerFactory {

    public ViewExpiredExceptionHandlerFactory(ExceptionHandlerFactory wrapped) {
        super(wrapped);
    }

    @Override
    public ExceptionHandler getExceptionHandler() {
        return new ViewExpiredExceptionHandler(getWrapped().getExceptionHandler());
    }
}
