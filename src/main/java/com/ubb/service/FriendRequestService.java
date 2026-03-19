package com.ubb.service;

import com.ubb.domain.FriendRequest;
import com.ubb.domain.RequestStatus;
import com.ubb.domain.User;
import com.ubb.observer.Observer;
import com.ubb.repo.FriendRequestDbRepository;
import com.ubb.repo.InMemoryFriendshipRepo;
import com.ubb.repo.Repository;
import javafx.application.Platform;

import java.util.ArrayList;
import java.util.List;

public class FriendRequestService {

    private final FriendRequestDbRepository reqRepo;
    private final Repository<Long, User> userRepo;
    private final InMemoryFriendshipRepo friendshipRepo;  // ca sa verificam ca exista
    private final FriendshipService friendshipService;     // ca sa creem prietenia la accept
    private final List<Observer> observers = new ArrayList<>();

    public void addObserver(Observer o) { observers.add(o); }
    public void removeObserver(Observer o) { observers.remove(o); }

    private void notifyObservers(String message) {
        for (Observer o : observers) {
            Platform.runLater(() -> o.update(null, message));
        }
    }
    public FriendRequestService(FriendRequestDbRepository reqRepo,
                                Repository<Long, User> userRepo,
                                InMemoryFriendshipRepo friendshipRepo,
                                FriendshipService friendshipService) {
        this.reqRepo = reqRepo;
        this.userRepo = userRepo;
        this.friendshipRepo = friendshipRepo;
        this.friendshipService = friendshipService;
    }

    public void sendRequest(Long id, Long fromId, Long toId) {
        if (fromId.equals(toId)) throw new RuntimeException("Nu poti trimite cerere catre tine");
        if (userRepo.find(fromId) == null || userRepo.find(toId) == null)
            throw new RuntimeException("User inexistent");
        if (friendshipRepo.exists(fromId, toId))
            throw new RuntimeException("Sunteti deja prieteni");
        if (reqRepo.existsPendingBetween(fromId, toId))
            throw new RuntimeException("Exista deja o cerere PENDING intre voi");
        // cream frindrequestul si il adaugam in repo in baza de date
        FriendRequest r = new FriendRequest(id, fromId, toId, RequestStatus.PENDING);
        reqRepo.save(r);
        notifyObservers("FRIEND_REQUEST_SENT");// notificam obsreverii ca sa trimis cererea
    }

    public void respondToRequest(Long requestId, boolean accept) {
        FriendRequest r = reqRepo.find(requestId);
        if (r == null) throw new RuntimeException("Cerere inexistenta");
        if (r.getStatus() != RequestStatus.PENDING)
            throw new RuntimeException("Cererea nu mai e PENDING");

        if (accept) {
            reqRepo.updateStatus(requestId, RequestStatus.APPROVED);
            // acum creeam prietenia (doar la accept)
            friendshipService.addFriendship(r.getFromId(), r.getToId());
        } else {
            reqRepo.updateStatus(requestId, RequestStatus.REJECTED);
        }
        notifyObservers("FRIEND_REQUEST_UPDATED");// notificam ca s a schimbat statusul
    }
// lista de cereri pt un user
    public List<FriendRequest> getPendingForUser(Long userId) {
        return reqRepo.findPendingForUser(userId);
    }
}
