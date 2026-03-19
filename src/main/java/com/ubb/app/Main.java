
package com.ubb.app;

import com.ubb.domain.Card;
import com.ubb.domain.Duck;
import com.ubb.domain.Event;
import com.ubb.domain.User;
import com.ubb.repo.*;

import com.ubb.service.*;
import com.ubb.ui.Console;
import com.ubb.validators.FriendshipValidator;

public class Main {
    public static void main(String[] args) {

        String url = "jdbc:postgresql://localhost:5432/ducksocial";
        String dbUser = "postgres";
        String dbPass = "ana05lia08";
        // Repo utilizatori (validatorul specific e în UserService -> Person/Duck validators)
        UserDbRepository userRepo =  new UserDbRepository(url, dbUser, dbPass);// carduri din fișier
        Repository<Long, Card<Duck>> cardRepo = new CardDbRepository(url,dbUser,dbPass,userRepo);






        // Repo prietenii
        InMemoryFriendshipRepo friendshipRepo =  new FriendshipDbRepository(url, dbUser, dbPass, new FriendshipValidator());

        // Service  separate
        UserService userSrv = new UserService(userRepo, friendshipRepo);
        FriendshipService friendSrv = new FriendshipService(friendshipRepo,userRepo);
        FriendRequestDbRepository reqRepo =
                new FriendRequestDbRepository(url, dbUser, dbPass);

        FriendRequestService reqSrv =
                new FriendRequestService(reqRepo, userRepo, friendshipRepo, friendSrv);

        CommunityService commSrv = new CommunityService(userRepo, friendshipRepo);
        CardService cardSrv = new CardService(cardRepo, userRepo);
        Repository<Long, Event> eventRepo = new EventDbRepository(url,dbUser,dbPass,userRepo);
        //EventService eventSrv = new EventService(eventRepo, userRepo);

        // UI de consola
        //new Console(userSrv, friendSrv, commSrv,cardSrv,eventSrv).run();
    }
}
