package pl.edu.pg.eti.kask.pzw.chat.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.websocket.CloseReason;
import jakarta.websocket.Session;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;

@ApplicationScoped
public class ChatSessions {

    public static final String HTTP_SESSION_ID = "httpSessionId";

    private final Set<Session> sessions = ConcurrentHashMap.newKeySet();

    public void add(Session session) {
        sessions.add(session);
    }

    public void remove(Session session) {
        sessions.remove(session);
    }

    public void sendToEveryone(String message) {
        send(message, session -> true);
    }

    public void sendToUsers(Set<String> logins, String message) {
        send(message, session -> logins.contains(session.getUserPrincipal().getName()));
    }

    public void closeForHttpSession(String httpSessionId) {
        sessions.stream()
                .filter(session -> httpSessionId.equals(session.getUserProperties().get(HTTP_SESSION_ID)))
                .forEach(this::close);
    }

    private void send(String message, Predicate<Session> recipients) {
        sessions.stream().filter(Session::isOpen).filter(recipients).forEach(session -> {
            try {
                synchronized (session) {
                    session.getBasicRemote().sendText(message);
                }
            } catch (IOException e) {
                sessions.remove(session);
            }
        });
    }

    private void close(Session session) {
        sessions.remove(session);
        try {
            session.close(new CloseReason(CloseReason.CloseCodes.VIOLATED_POLICY, "Logged out"));
        } catch (IOException e) {
        }
    }

}
