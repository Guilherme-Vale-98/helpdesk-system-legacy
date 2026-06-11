package org.gui.helpdesk.domain.enums;

public enum TicketStatus {
    OPEN,
    ASSIGNED,
    IN_PROGRESS,
    WAITING_FOR_CUSTOMER,
    WAITING_FOR_AGENT,
    RESOLVED,
    CLOSED;

    /**
     * The ticket lifecycle as data: which moves are legal from each state.
     * CLOSED is terminal; RESOLVED can only be closed or reopened.
     */
    public boolean canTransitionTo(TicketStatus target) {
        if (target == this) {
            return false;
        }
        return switch (this) {
            case OPEN -> target == ASSIGNED || target == IN_PROGRESS || target == RESOLVED;
            case ASSIGNED, IN_PROGRESS, WAITING_FOR_CUSTOMER, WAITING_FOR_AGENT ->
                    target == IN_PROGRESS || target == WAITING_FOR_CUSTOMER
                            || target == WAITING_FOR_AGENT || target == RESOLVED;
            case RESOLVED -> target == CLOSED || target == OPEN || target == ASSIGNED;
            case CLOSED -> false;
        };
    }
}
