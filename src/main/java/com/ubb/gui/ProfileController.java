package com.ubb.gui;

import com.ubb.domain.*;
import com.ubb.service.EventService;
import com.ubb.service.FriendshipService;
import com.ubb.service.UserService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class ProfileController {

    @FXML private Label lblName;
    @FXML private Label lblUsername;
    @FXML private Label lblType;

    // person
    @FXML private VBox boxPerson;
    @FXML private Label lblBirthDate;
    @FXML private Label lblEmpathy;

    // duck
    @FXML private VBox boxDuck;
    @FXML private Label lblDuckTip;
    @FXML private Label lblDuckViteza;
    @FXML private Label lblDuckRez;

    @FXML private Label lblFriendsCount;
    @FXML private Label lblEventsCount;

    @FXML private ListView<User> listFriends;
    @FXML private ListView<Event> listEvents;

    private UserService userService;
    private FriendshipService friendshipService;
    private EventService eventService;
    private User loggedUser;

    private final ObservableList<User> friendsModel = FXCollections.observableArrayList();
    private final ObservableList<Event> eventsModel = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        listFriends.setItems(friendsModel);
        listEvents.setItems(eventsModel);

        listFriends.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(User u, boolean empty) {
                super.updateItem(u, empty);
                setText(empty || u == null ? "" : u.displayName());
            }
        });

        listEvents.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Event e, boolean empty) {
                super.updateItem(e, empty);
                setText(empty || e == null ? "" : e.getName());
            }
        });


        setBoxVisible(boxPerson, false);
        setBoxVisible(boxDuck, false);
    }

    public void setServices(UserService userService,
                            FriendshipService friendshipService,
                            EventService eventService,
                            User loggedUser) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.eventService = eventService;
        this.loggedUser = loggedUser;

        loadProfile();
    }

    private void loadProfile() {
        // nume + username
        lblName.setText(loggedUser.displayName());
        lblUsername.setText("@" + loggedUser.getUsername());

        // tip + info specific
        if (loggedUser instanceof Person p) {
            lblType.setText("Tip: PERSON");

            setBoxVisible(boxPerson, true);
            setBoxVisible(boxDuck, false);

            lblBirthDate.setText("Data nasterii: " + (p.getDataNasterii() == null ? "-" : p.getDataNasterii()));
            lblEmpathy.setText("Empatie: " + p.getNivelEmpatie());

        } else if (loggedUser instanceof Duck d) {
            lblType.setText("Tip: DUCK");

            setBoxVisible(boxPerson, false);
            setBoxVisible(boxDuck, true);

            lblDuckTip.setText("Tip rata: " + d.getTip());
            lblDuckViteza.setText("Viteza: " + d.getViteza());
            lblDuckRez.setText("Rezistenta: " + d.getRezistenta());
        }

        // prieteni
        List<User> friends = getFriendsOf(loggedUser.getId());
        friendsModel.setAll(friends);
        lblFriendsCount.setText("Prieteni: " + friends.size());

        // evenimente la care este abonat
        List<Event> myEvents = StreamSupport.stream(eventService.getAllEvents().spliterator(), false)
                .filter(e -> e.getSubscribers().contains(loggedUser))
                .collect(Collectors.toList());

        eventsModel.setAll(myEvents);
        lblEventsCount.setText("Evenimente abonate: " + myEvents.size());
    }

    private List<User> getFriendsOf(Long myId) {
        // ia toate prieteniile si extrage celalalt id
        Set<Long> friendIds = StreamSupport.stream(friendshipService.getAllFriendships().spliterator(), false)
                .flatMap(f -> {
                    Friendship fr = (Friendship) f;
                    if (fr.getId1().equals(myId)) return java.util.stream.Stream.of(fr.getId2());
                    if (fr.getId2().equals(myId)) return java.util.stream.Stream.of(fr.getId1());
                    return java.util.stream.Stream.empty();
                })
                .collect(Collectors.toSet());

        List<User> rez = new ArrayList<>();
        for (Long id : friendIds) {
            User u = userService.findUser(id);
            if (u != null) rez.add(u);
        }
        return rez;
    }

    private void setBoxVisible(VBox box, boolean visible) {
        box.setVisible(visible);
        box.setManaged(visible); // sa nu ocupe spatiu cand e ascuns
    }
}
