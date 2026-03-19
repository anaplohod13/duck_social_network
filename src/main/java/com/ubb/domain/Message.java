package com.ubb.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Message {
    protected Long id;
    protected User from;
    protected List<User> to;
    protected String message;
    protected LocalDateTime date;

    public Message(Long id, User from, List<User> to, String message, LocalDateTime date) {
        if (id == null) throw new RuntimeException("Id null");
        if (from == null) throw new RuntimeException("From null");
        if (to == null) throw new RuntimeException("To null");
        if (to.isEmpty()) throw new RuntimeException("Lista 'to' vida");
        if (message == null || message.trim().isEmpty()) throw new RuntimeException("Mesaj gol");
        if (date == null) throw new RuntimeException("Data null");

        this.id = id;
        this.from = from;
        // copiem lista ca sa nu fie modificata din exterior
        this.to = new ArrayList<>(to);
        this.message = message.trim();
        this.date = date;
    }

    public Long getId() {
        return id;
    }

    public User getFrom() {
        return from;
    }

    public List<User> getTo() {
        return to;
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getDate() {
        return date;
    }

    @Override
    public String toString() {
        return "Message{" +
                "id=" + id +
                ", from=" + from.getId() +
                ", to=" + to.size() +
                ", message='" + message + '\'' +
                ", date=" + date +
                '}';
    }
}
