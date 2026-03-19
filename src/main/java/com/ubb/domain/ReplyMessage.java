package com.ubb.domain;

import java.time.LocalDateTime;
import java.util.List;

public class ReplyMessage extends Message {
    private Message repliedTo; // mesajul la care raspund

    public ReplyMessage(Long id, User from, List<User> to, String message, LocalDateTime date, Message repliedTo) {
        super(id, from, to, message, date);
        if (repliedTo == null) throw new RuntimeException("Mesajul la care raspunzi este null");
        this.repliedTo = repliedTo;
    }

    public Message getRepliedTo() {
        return repliedTo;
    }

    @Override
    public String toString() {
        return "ReplyMessage{" +
                "id=" + id +
                ", replyTo=" + repliedTo.getId() +
                ", from=" + from.getId() +
                ", to=" + to.size() +
                ", message='" + message + '\'' +
                ", date=" + date +
                '}';
    }
}
