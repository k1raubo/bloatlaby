package pl.edu.pg.eti.kask.pzw.chat.event;

import java.time.LocalTime;

/**
 * Event describing a chat message.
 *
 * @param sender    login of the sender
 * @param recipient login of the recipient, {@code null} for a message to everyone
 * @param text      content of the message
 * @param time      when the message was sent
 */
public record ChatMessage(String sender, String recipient, String text, LocalTime time) {
}
