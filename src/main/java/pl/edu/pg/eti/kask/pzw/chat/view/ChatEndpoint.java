package pl.edu.pg.eti.kask.pzw.chat.view;

import jakarta.inject.Inject;
import jakarta.servlet.http.HttpSession;
import jakarta.websocket.CloseReason;
import jakarta.websocket.HandshakeResponse;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnError;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.HandshakeRequest;
import jakarta.websocket.server.ServerEndpoint;
import jakarta.websocket.server.ServerEndpointConfig;
import pl.edu.pg.eti.kask.pzw.chat.service.ChatSessions;

import java.io.IOException;

/**
 * Web socket through which the browser receives chat messages. The address is covered by the security constraint of the
 * {@code /chat/*} views, so only a logged-in user can open it. Messages are sent with AJAX, never through the socket.
 */
@ServerEndpoint(value = "/chat/socket", configurator = ChatEndpoint.HttpSessionConfigurator.class)
public class ChatEndpoint {

    @Inject
    private ChatSessions chatSessions;

    @OnOpen
    public void open(Session session) throws IOException {
        if (session.getUserPrincipal() == null) {
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Login required"));
            return;
        }
        chatSessions.add(session);
    }

    @OnClose
    public void close(Session session) {
        chatSessions.remove(session);
    }

    @OnError
    public void error(Session session, Throwable error) {
        chatSessions.remove(session);
    }

    /**
     * Remembers the HTTP session of the handshake, so the socket can be closed when that session ends.
     */
    public static class HttpSessionConfigurator extends ServerEndpointConfig.Configurator {

        @Override
        public void modifyHandshake(ServerEndpointConfig config, HandshakeRequest request, HandshakeResponse response) {
            if (request.getHttpSession() instanceof HttpSession session) {
                config.getUserProperties().put(ChatSessions.HTTP_SESSION_ID, session.getId());
            }
        }

    }

}
