package com.ubb.service;
import com.ubb.domain.Event;
import com.ubb.observer.Observer;
import com.ubb.domain.Message;
import com.ubb.domain.ReplyMessage;
import com.ubb.domain.User;
import com.ubb.repo.MessageDbRepository;
import com.ubb.repo.Repository;
import javafx.application.Platform;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MessageService {
    private final MessageDbRepository msgRepo;
    private final Repository<Long, User> userRepo;
    private final List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer o) { observers.add(o); }
    public void removeObserver(Observer o) { observers.remove(o); }

    private void notifyObservers(Event event, String message) {
        for (Observer o : observers) {
            final Observer obs = o;// punem asa ca sa se notifice toti observerii
            Platform.runLater(() -> obs.update(event, message));
        }
    }


    public MessageService(MessageDbRepository msgRepo, Repository<Long, User> userRepo) {
        this.msgRepo = msgRepo;
        this.userRepo = userRepo;
    }

    // 1) trimite mesaj
    public void sendMessage(Long id, Long fromId, List<Long> toIds, String text) {
        User from = userRepo.find(fromId);
        if (from == null) throw new RuntimeException("From invalid");

        if (toIds == null || toIds.isEmpty()) throw new RuntimeException("Lista destinatari vida");

        List<User> toUsers = new ArrayList<>();
        for (Long tid : toIds) {
            User u = userRepo.find(tid);
            if (u == null) throw new RuntimeException("Destinatar invalid: " + tid);
            toUsers.add(u);
        }

        Message m = new Message(id, from, toUsers, text, LocalDateTime.now());
        msgRepo.save(m);
        notifyObservers(null, "MESSAGE_SENT");

    }

    // lista parteneri de chat pt user logat
    public List<User> getChatPartners(Long userId) {
        List<Long> ids = msgRepo.findChatPartnerIds(userId);

        List<User> partners = new ArrayList<>();
        for (Long id : ids) {
            User u = userRepo.find(id);
            if (u != null) partners.add(u);
        }
        return partners;
    }

    // conversatia dintre user logat si partener
    public List<Message> getConversation(Long u1, Long u2) {
        // aici repo deja ordoneaza by date_time
        return msgRepo.findConversation(u1, u2);
    }

    // mesaj reply
    public void replyMessage(Long id, Long fromId, List<Long> toIds, String text, Long repliedToId) {
        User from = userRepo.find(fromId);
        if (from == null) throw new RuntimeException("From invalid");

        List<User> toUsers = new ArrayList<>();
        for (Long tid : toIds) {
            User u = userRepo.find(tid);
            if (u == null) throw new RuntimeException("Destinatar invalid: " + tid);
            toUsers.add(u);
        }

        Message replied = msgRepo.findOneMessage(repliedToId);
        if (replied == null) throw new RuntimeException("Mesaj reply inexistent");

        ReplyMessage rm = new ReplyMessage(id, from, toUsers, text, LocalDateTime.now(), replied);
        msgRepo.save(rm);
        notifyObservers(null, "MESSAGE_SENT");
    }
}
