package com.ubb.service;

import com.ubb.domain.User;
import com.ubb.domain.Friendship;
import com.ubb.repo.FriendshipException; // foloseste exceptia ta
import com.ubb.repo.InMemoryFriendshipRepo;
import com.ubb.repo.Repository;
import com.ubb.validators.FriendshipValidator;
import com.ubb.validators.ValidatorException;

public class FriendshipService {
    private final InMemoryFriendshipRepo friendshipRepo;
    private final Repository<Long, User> userRepo;       // <— nou
    private final FriendshipValidator friendshipVal = new FriendshipValidator();

    public FriendshipService(InMemoryFriendshipRepo friendshipRepo,
                             Repository<Long, User> userRepo) {  // <— nou
        this.friendshipRepo = friendshipRepo;
        this.userRepo = userRepo;
    }

    public void addFriendship(long id1, long id2) {
        // verifica existenta userilor
        if (userRepo.find(id1) == null || userRepo.find(id2) == null) {
            throw new FriendshipException("User inexistent");
        }

        Friendship f = new Friendship(id1, id2);
        try {
            friendshipVal.validate(f); // include verificarea sa nu fii prieten cu tine
        } catch (ValidatorException e) {
            throw new FriendshipException("Eroare validare: " + e.getMessage());
        }

        if (friendshipRepo.exists(id1, id2))
            throw new FriendshipException("Prietenia exista deja");

        friendshipRepo.save(f);
    }

    public void removeFriendship(long id1, long id2) {
        Friendship deleted = friendshipRepo.delete(id1, id2);
        if (deleted == null)
            throw new FriendshipException("Nu exista prietenie intre utilizatori");
    }

    public Iterable<Friendship> getAllFriendships() {
        return friendshipRepo.getAll();
    }
}
