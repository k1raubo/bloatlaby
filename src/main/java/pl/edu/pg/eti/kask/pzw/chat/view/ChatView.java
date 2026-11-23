package pl.edu.pg.eti.kask.pzw.chat.view;

import jakarta.annotation.PostConstruct;
import jakarta.faces.application.FacesMessage;
import jakarta.faces.context.FacesContext;
import jakarta.faces.view.ViewScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;
import pl.edu.pg.eti.kask.pzw.chat.service.ChatService;
import pl.edu.pg.eti.kask.pzw.user.entity.User;
import pl.edu.pg.eti.kask.pzw.user.service.UserService;
import pl.edu.pg.eti.kask.pzw.view.ViewResponses;

import java.io.Serializable;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Backing bean of the chat. View scoped, so the selected recipient is kept between AJAX requests.
 */
@Named
@ViewScoped
public class ChatView implements Serializable {

    private final ChatService chatService;

    private final UserService userService;

    private final SecurityContext securityContext;

    private List<String> recipients;

    private String recipient;

    private String text;

    /**
     * Required by CDI to create a client proxy.
     */
    protected ChatView() {
        this(null, null, null);
    }

    @Inject
    public ChatView(ChatService chatService, UserService userService, SecurityContext securityContext) {
        this.chatService = chatService;
        this.userService = userService;
        this.securityContext = securityContext;
    }

    @PostConstruct
    void init() {
        String login = securityContext.getCallerPrincipal().getName();
        recipients = userService.findAll().stream().map(User::getLogin).filter(other -> !other.equals(login))
                .sorted().toList();
    }

    /**
     * Sends the message and clears the input. The message itself arrives through the web socket.
     */
    public void send() {
        try {
            chatService.send(text, recipient);
            text = null;
        } catch (NoSuchElementException e) {
            FacesContext.getCurrentInstance().addMessage("chat:recipient",
                    new FacesMessage(FacesMessage.SEVERITY_ERROR, ViewResponses.message("chat.noRecipient"), null));
        }
    }

    public List<String> getRecipients() {
        return recipients;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

}
