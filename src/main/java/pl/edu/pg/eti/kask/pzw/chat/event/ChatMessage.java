package pl.edu.pg.eti.kask.pzw.chat.event;

import java.time.LocalTime;

public record ChatMessage(String sender, String recipient, String text, LocalTime time) {
}
