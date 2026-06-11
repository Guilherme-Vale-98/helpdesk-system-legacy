package org.gui.helpdesk.web;

import jakarta.faces.FacesException;
import jakarta.faces.application.ViewExpiredException;
import jakarta.faces.context.ExceptionHandler;
import jakarta.faces.context.ExceptionHandlerWrapper;
import jakarta.faces.context.FacesContext;
import jakarta.faces.event.ExceptionQueuedEvent;
import java.io.IOException;
import java.util.Iterator;

/**
 * Mojarra wraps ViewExpiredException in FacesException, so the web.xml
 * error-page mapping never matches it — the JSF-level ExceptionHandler is
 * the reliable place to catch it and send the user somewhere friendly.
 */
public class ViewExpiredExceptionHandler extends ExceptionHandlerWrapper {

    public ViewExpiredExceptionHandler(ExceptionHandler wrapped) {
        super(wrapped);
    }

    @Override
    public void handle() throws FacesException {
        Iterator<ExceptionQueuedEvent> events = getUnhandledExceptionQueuedEvents().iterator();
        while (events.hasNext()) {
            Throwable exception = events.next().getContext().getException();
            if (findViewExpired(exception) != null) {
                FacesContext context = FacesContext.getCurrentInstance();
                try {
                    context.getExternalContext().redirect(
                            context.getExternalContext().getRequestContextPath()
                                    + "/error/expired.xhtml");
                } catch (IOException e) {
                    throw new FacesException(e);
                } finally {
                    events.remove(); // mark it handled, or JSF rethrows it
                }
            }
        }
        getWrapped().handle(); // everything else: default behavior
    }

    private ViewExpiredException findViewExpired(Throwable exception) {
        while (exception != null) {
            if (exception instanceof ViewExpiredException vee) {
                return vee;
            }
            exception = exception.getCause();
        }
        return null;
    }
}
