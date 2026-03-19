package com.ubb.service;

import com.ubb.domain.Duck;
import com.ubb.domain.Person;
import com.ubb.domain.TipRata;
import com.ubb.domain.User;
import com.ubb.repo.InMemoryFriendshipRepo;
import com.ubb.repo.Repository;
import com.ubb.repo.UserDbRepository;
import com.ubb.repo.paging.Page;
import com.ubb.validators.DuckValidator;
import com.ubb.validators.PersonValidator;
import com.ubb.validators.ValidatorException;

import java.util.ArrayList;
import java.util.List;

public class UserService {

    private  Repository<Long, User> userRepo;
    private final InMemoryFriendshipRepo friendshipRepo;
    private  PersonValidator personVal = new PersonValidator();
    private  DuckValidator duckVal = new DuckValidator();

    public UserService(Repository<Long, User> userRepo, InMemoryFriendshipRepo friendshipRepo) {
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
    }

    public void addUser(User u) {
        try {
            if (u instanceof Person p) personVal.validate(p);
            else if (u instanceof Duck d) duckVal.validate(d);
            else throw new RuntimeException("Tip necunoscut de utilizator");
        } catch (ValidatorException e) {
            throw new RuntimeException("Eroare validare: " + e.getMessage());
        }

        if (userRepo.find(u.getId()) != null)
            throw new RuntimeException("Exista deja un utilizator cu acest Id");
        userRepo.save(u);// adaugam
    }

    public void removeUser(long id) {
        if (userRepo.find(id) == null)
            throw new RuntimeException("Utilizator inexistent!");
        userRepo.delete(id);
        friendshipRepo.deleteAllWith(id);// daca stergem userul trebuie sa stergem si prieteniile

    }

    public Iterable<User> getAllUsers() {
        return userRepo.getAll();
    }

    public User findUser(long id) {
        return userRepo.find(id);
    }

    public Page<Duck> getDucksPage(int page, int size, TipRata tip) {
        UserDbRepository repo = (UserDbRepository) userRepo;

        List<Duck> elems = new ArrayList<>();
        for (User u : repo.getDucksPage(page, size, tip)) {
            // aici vor fi doar DUCK, dar pastram safe:
            if (u instanceof Duck d) elems.add(d);
        }

        long total = repo.countDucks(tip);
        return new Page<>(elems, total);
    }

}
