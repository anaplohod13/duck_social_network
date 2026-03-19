package com.ubb.service;

import com.ubb.domain.*;
import com.ubb.observer.Observer;
import com.ubb.race.Culoar;
import com.ubb.race.RezultatCursa;
import com.ubb.repo.EventDbRepository;
import com.ubb.repo.Repository;
import com.ubb.validators.EventValidator;
import com.ubb.validators.ValidatorException;
import javafx.application.Platform;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

public class EventService {

    private  Repository<Long, Event> eventRepo;//repo de eventuri
    private  Repository<Long, User> userRepo;//repo de useri
    private  EventValidator validator = new EventValidator(); // validator event
    private final ExecutorService executor;
    private final List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer o) { observers.add(o); }
    public void removeObserver(Observer o) { observers.remove(o); }

    private void notifyObservers(Event ev,String msg) {
        for (Observer o : observers) {
            final Observer obs = o;
            Platform.runLater(() -> obs.update(ev, msg));
        }
    }


    public EventService(Repository<Long, Event> eventRepo,
                        Repository<Long, User> userRepo,ExecutorService executor) {
        this.eventRepo = eventRepo;
        this.userRepo = userRepo;
        this.executor = executor;
    }

    /** Adauga un eveniment nou de tip RaceEvent (id, name, M) */
    public void addRaceEvent(Long id, String name, int M) {
        Event e = new RaceEvent(id, name, M);
        try {
            validator.validate(e);
        } catch (ValidatorException ex) {
            throw new RuntimeException("Eroare validare: " + ex.getMessage());
        }
        if (eventRepo.find(id) != null)
            throw new RuntimeException("Exista deja un event cu acest id");
        eventRepo.save(e);
    }

    /** Aboneaza un user existent la un event existent. */
    public void subscribeUser(Long eventId, Long userId) {
        Event e = eventRepo.find(eventId);
        if (e == null) throw new RuntimeException("Event inexistent");
        User u = userRepo.find(userId);
        if (u == null) throw new RuntimeException("User inexistent");
        if (e.getSubscribers().contains(u)) throw new RuntimeException("Deja abonat");

        e.subscribe(u);

        if (eventRepo instanceof EventDbRepository dbRepo) {
            dbRepo.persistSubscribe(eventId, userId);
        }
    }


    /** Porneste evenimentul (apeleaza startEvent si notifica). */
    public void startEvent(Long eventId, Scanner sc) {
        Event e = eventRepo.find(eventId);
        if (e == null)
            throw new RuntimeException("Event inexistent");

        // citim distantele balizelor
        if (e instanceof RaceEvent raceEvent) {
            System.out.print("Introdu distantele celor " + raceEvent.getM() + " balize (int): ");
            String line = sc.nextLine();
            String[] parts = line.trim().split("\\s+");
            if (parts.length != raceEvent.getM())
                throw new RuntimeException("Numar gresit de distante!");

            int[] balize = new int[raceEvent.getM()];
            for (int i = 0; i < parts.length; i++)
                balize[i] = Integer.parseInt(parts[i]);

            // cream culoarele si pornim evenimentul
            Culoar[] lanes = RaceEvent.makeLanesFromDistances(balize);
            raceEvent.runRaceBT(lanes, userRepo.getAll());
        } else {
            e.startEvent(userRepo.getAll());
        }
    }

// metoda asincrona

    public CompletableFuture<Void> startEventAsync(Long eventId, int[] balize) {
        return CompletableFuture.runAsync(() -> {


            Event e = eventRepo.find(eventId);

            if (e == null) throw new RuntimeException("Event inexistent");
            notifyObservers(e,"EVENT_STARTED");

            try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            notifyObservers(e, "EVENT_UPDATE: cursa ruleaza...");

            try { Thread.sleep(500); } catch (InterruptedException ignored) {}
            notifyObservers(e, "EVENT_UPDATE: aproape de final...");

            if (e instanceof RaceEvent raceEvent) {
                if (balize.length != raceEvent.getM())
                    throw new RuntimeException("Numar gresit de distante!");

                Culoar[] lanes = RaceEvent.makeLanesFromDistances(balize);
                RezultatCursa rez = raceEvent.runRaceBT(lanes, userRepo.getAll());

                notifyObservers(e, "EVENT_FINISHED time=" + rez.getTimp());
            } else {
                e.startEvent(userRepo.getAll());
            }


        }, executor);
    }



    /** Listeaza toate evenimentele. */
    public Iterable<Event> getAllEvents() {
        return eventRepo.getAll();
    }

    /** Cauta un event dupa id. */
    public Event findEvent(Long id) {
        return eventRepo.find(id);
    }
}
