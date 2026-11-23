package pl.edu.pg.eti.kask.pzw.chat.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Event;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import pl.edu.pg.eti.kask.pzw.chat.event.ChatMessage;
import pl.edu.pg.eti.kask.pzw.chat.event.ToEveryone;
import pl.edu.pg.eti.kask.pzw.chat.event.ToUser;
import pl.edu.pg.eti.kask.pzw.security.Authorization;
import pl.edu.pg.eti.kask.pzw.user.entity.UserRoles;
import pl.edu.pg.eti.kask.pzw.user.repository.UserRepository;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.NoSuchElementException;

/**
 * Accepts chat messages from logged-in users and publishes them as CDI events. It does not know how they are delivered.
 */
@ApplicationScoped
@Transactional
public class ChatService {

    private final Authorization authorization;

    private final UserRepository userRepository;

    private final Event<ChatMessage> toEveryone;

    private final Event<ChatMessage> toUser;

    /**
     * Required by CDI to create a client proxy.
     */
    protected ChatService() {
        this(null, null, null, null);
    }

    @Inject
    public ChatService(Authorization authorization, UserRepository userRepository,
                       @ToEveryone Event<ChatMessage> toEveryone, @ToUser Event<ChatMessage> toUser) {
        this.authorization = authorization;
        this.userRepository = userRepository;
        this.toEveryone = toEveryone;
        this.toUser = toUser;
    }

    /**
     * @param recipient login of the recipient, {@code null} or blank to send the message to everyone
     * @throws NoSuchElementException if the recipient does not exist
     */
    public void send(String text, String recipient) {
        authorization.requireAnyRole(UserRoles.ADMIN, UserRoles.USER);
        String sender = authorization.callerLogin();
        LocalTime time = LocalTime.now().truncatedTo(ChronoUnit.SECONDS);
        if (recipient == null || recipient.isBlank()) {
            toEveryone.fire(new ChatMessage(sender, null, text, time));
            return;
        }
        userRepository.findByLogin(recipient).orElseThrow();
        toUser.fire(new ChatMessage(sender, recipient, text, time));
    }

}
