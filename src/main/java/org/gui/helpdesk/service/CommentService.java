package org.gui.helpdesk.service;

import java.util.List;
import org.gui.helpdesk.domain.TicketComment;
import org.gui.helpdesk.domain.User;
import org.gui.helpdesk.dto.AddCommentCommand;

public interface CommentService {

    TicketComment addPublicComment(AddCommentCommand command, User currentUser);

    TicketComment addInternalNote(AddCommentCommand command, User currentUser);

    /** Comments the current user may see: staff get all, the creator gets public only. */
    List<TicketComment> listComments(Long ticketId, User currentUser);
}
