package com.ubb.repo;

import com.ubb.domain.Friendship;
import com.ubb.validators.Validator;
import com.ubb.validators.ValidatorException;

import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Set;

public class InMemoryFriendshipRepo {
    private final Set<Friendship> friendships = new LinkedHashSet<>();
    private final Validator<Friendship> validator;

    public InMemoryFriendshipRepo(Validator<Friendship> validator) {
        this.validator = validator;
    }

    public boolean exists(Long id1, Long id2) {
        for (Friendship f : friendships) {
            if (suntPrieteni(f, id1, id2)) return true;
        }
        return false;
    }

    public Friendship save(Friendship f) {
        try { validator.validate(f); }
        catch (ValidatorException e) { throw new RuntimeException(e.getMessage()); }

        if (exists(f.getId1(), f.getId2()))
            throw new FriendshipException("Prietenia exista deja");

        friendships.add(f);
        return null;
    }

    public Friendship delete(Long id1, Long id2) {
        Iterator<Friendship> it = friendships.iterator();
        while (it.hasNext()) {
            Friendship f = it.next();
            if (suntPrieteni(f, id1, id2)) {
                it.remove();
                return f;
            }
        }
        return null;
    }

    public Iterable<Friendship> getAll() {
        return friendships;
    }

    public long size() {
        return friendships.size();
    }

    // pentru stergerea user-ului: elimina toate prieteniile in care apare userId
    public void deleteAllWith(Long userId) {
        Iterator<Friendship> it = friendships.iterator();
        while (it.hasNext()) {
            Friendship f = it.next();
            if (f.getId1().equals(userId) || f.getId2().equals(userId)) {
                it.remove();
            }
        }
    }

    private boolean suntPrieteni(Friendship f, Long id1, Long id2) {
        return (f.getId1().equals(id1) && f.getId2().equals(id2)) ||
                (f.getId1().equals(id2) && f.getId2().equals(id1));
    }
}
