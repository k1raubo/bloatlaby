package pl.edu.pg.eti.kask.pzw.chat.view;

import jakarta.inject.Inject;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;
import pl.edu.pg.eti.kask.pzw.chat.service.ChatSessions;

/**
 * Closes the chat sockets of an HTTP session that ended (logout or timeout).
 */
@WebListener
public class ChatSessionListener implements HttpSessionListener {

    @Inject
    private ChatSessions chatSessions;

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        chatSessions.closeForHttpSession(event.getSession().getId());
    }

}
