package com.ubb.service;

import com.ubb.domain.Card;
import com.ubb.domain.Duck;
import com.ubb.domain.User;
import com.ubb.repo.CardDbRepository;
import com.ubb.repo.Repository;

public class CardService {
    private final Repository<Long, Card<Duck>> cardRepo;
    private final Repository<Long, User> userRepo;

    public CardService(Repository<Long, Card<Duck>> cardRepo, Repository<Long, User> userRepo) {
        this.cardRepo = cardRepo;
        this.userRepo = userRepo;
    }

    // C - create
    public void addCard(Long id, String nume) {
        if (id == null || nume == null || nume.trim().isEmpty())
            throw new RuntimeException("Date card invalide");
        if (cardRepo.find(id) != null)
            throw new RuntimeException("Exista deja un card cu acest id");
        cardRepo.save(new Card<>(id, nume.trim()));
    }

    // R - read
    public Iterable<Card<Duck>> getAllCards() {
        return cardRepo.getAll();
    }

    public Card<Duck> findCard(Long id) {
        return cardRepo.find(id);
    }

    // D - delete
    public void removeCard(Long id) {
        if (cardRepo.delete(id) == null)
            throw new RuntimeException("Card inexistent");
    }

    // Adauga o rata intr-un card (dupa id-urile lor)
    public void addDuckToCard(Long cardId, Long duckUserId) {
        Card<Duck> c = cardRepo.find(cardId);
        if (c == null) throw new RuntimeException("Card inexistent");

        User u = userRepo.find(duckUserId);
        if (!(u instanceof Duck d)) throw new RuntimeException("Userul nu este rata");

        if (c.getMembri().contains(d)) throw new RuntimeException("Deja in card");

        c.addDuck(d);

        if (cardRepo instanceof CardDbRepository dbRepo) {
            dbRepo.persistAddDuck(cardId, duckUserId);
        } else {
            cardRepo.delete(cardId);
            cardRepo.save(c);
        }
    }

    // Sterge o rata din card
    public void removeDuckFromCard(Long cardId, Long duckUserId) {
        Card<Duck> c = cardRepo.find(cardId);
        if (c == null) throw new RuntimeException("Card inexistent");

        User u = userRepo.find(duckUserId);
        if (u instanceof Duck d) {
            c.removeDuck(d);
            cardRepo.delete(cardId);
            cardRepo.save(c);
        }
    }

    // Performanta medie: (sum(v)+sum(r)) / (2*n)
    public double[] performantaMedie(Long cardId) {
        Card<Duck> c = cardRepo.find(cardId);
        if (c == null) throw new RuntimeException("Card inexistent");
        return c.getPerformantaMedie();
    }
}
