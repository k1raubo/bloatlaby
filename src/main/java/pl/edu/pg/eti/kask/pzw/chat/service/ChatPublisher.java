package pl.edu.pg.eti.kask.pzw.chat.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import jakarta.json.bind.Jsonb;
import pl.edu.pg.eti.kask.pzw.chat.event.ChatMessage;
import pl.edu.pg.eti.kask.pzw.chat.event.ToEveryone;
import pl.edu.pg.eti.kask.pzw.chat.event.ToUser;

import java.util.Map;
import java.util.Set;

/**
 * Receives chat events and delivers the messages through web sockets.
 */
@ApplicationScoped
public class ChatPublisher {

    private final ChatSessions chatSessions;

    private final Jsonb jsonb;

    /**
     * Required by CDI to create a client proxy.
     */
    protected ChatPublisher() {
        this(null, null);
    }

    @Inject
    public ChatPublisher(ChatSessions chatSessions, Jsonb jsonb) {
        this.chatSessions = chatSessions;
        this.jsonb = jsonb;
    }

    public void onMessageToEveryone(@Observes @ToEveryone ChatMessage message) {
        chatSessions.sendToEveryone(toJson(message));
    }

    /**
     * The sender also gets the message, so it appears in their conversation.
     */
    public void onMessageToUser(@Observes @ToUser ChatMessage message) {
        chatSessions.sendToUsers(Set.of(message.sender(), message.recipient()), toJson(message));
    }

    private String toJson(ChatMessage message) {
        return jsonb.toJson(Map.of("sender", message.sender(),
                "recipient", message.recipient() == null ? "" : message.recipient(),
                "text", message.text(),
                "time", message.time().toString()));
    }

}
