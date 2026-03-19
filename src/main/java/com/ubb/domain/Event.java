package com.ubb.domain;

import java.util.ArrayList;
import java.util.List;

public abstract class Event {
    private  Long id;
    private  String name;
    private  List<User> subscribers = new ArrayList<>();

    public Event(Long id, String name) {
        if (id == null || name == null || name.trim().isEmpty())
            throw new RuntimeException("Date event invalide");
        this.id = id;
        this.name = name.trim();
    }

    public Long getId() { return id; }
    public String getName() { return name; }

    public List<User> getSubscribers() { return subscribers; }

    // adauga un utilizator la lista de abonați
    public void subscribe(User u) {
        if (u == null) throw new RuntimeException("Subscriber null");
        if (!subscribers.contains(u)) subscribers.add(u);
    }

    // elimina un utilizator din lista de abonati
    public void unsubscribe(User u) {
        subscribers.remove(u);
    }

    // trimite notificare tuturor utilizatorilor abonați
    public void notifySubscribers(String message) {
        for (User u : subscribers) {
            u.update(this, message); // fiecare user primește notificarea
        }
    }

    @Override
    public String toString() {
        return "Event{" + id + ", " + name + ", subscribers=" + subscribers.size() + "}";
    }

    // Metoda abstracta: va fi implementata de RaceEvent
    public abstract void startEvent(Iterable<User> users);
}
