package com.ubb.gui;

import com.ubb.domain.Event;
import com.ubb.domain.FriendRequest;
import com.ubb.domain.User;
import com.ubb.observer.Observer;
import com.ubb.service.FriendRequestService;
import com.ubb.service.UserService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class FriendRequestsController implements Observer {

    // stanga -cererile primite
    @FXML private TableView<FriendRequest> tableRequests;// tabelul de cereri
    @FXML private TableColumn<FriendRequest, Long> colFrom;// de la cine
    @FXML private TableColumn<FriendRequest, String> colStatus;// status
    @FXML private Button btnAccept;
    @FXML private Button btnReject;
    @FXML private Label lblStatus;

    // dreapta -trimite cerere
    @FXML private ListView<User> listUsers;// lista de useri
    @FXML private Label lblSendStatus;// daca s a trimis cerrerea sau eroare

    private UserService userService;
    private FriendRequestService requestService;
    private User loggedUser;

    private final ObservableList<FriendRequest> requestsModel = FXCollections.observableArrayList();
    private final ObservableList<User> usersModel = FXCollections.observableArrayList();

    private boolean fxmlInitialized = false;

    @FXML
    public void initialize() {
        fxmlInitialized = true;

        // tabel cereri primite
        colFrom.setCellValueFactory(new PropertyValueFactory<>("fromId"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        tableRequests.setItems(requestsModel);

        // lista useri (ca la chat)
        listUsers.setItems(usersModel);
        listUsers.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(User u, boolean empty) {
                super.updateItem(u, empty);
                if (empty || u == null) setText("");
                else setText(u.getId() + " | " + u.displayName());
            }
        });

        // disable accept/reject daca nu e selectat nimic
        tableRequests.getSelectionModel().selectedItemProperty().addListener((obs, o, n) -> {
            boolean has = (n != null);
            btnAccept.setDisable(!has);
            btnReject.setDisable(!has);
        });

        btnAccept.setDisable(true);
        btnReject.setDisable(true);
    }

    public void setServices(UserService userService, FriendRequestService requestService, User loggedUser) {
        this.userService = userService;
        this.requestService = requestService;
        this.loggedUser = loggedUser;

        requestService.addObserver(this);// abonam la serviceul de requesturi

        if (fxmlInitialized) {
            loadAll();
        }
    }

    private void loadAll() {
        loadRequests();
        loadUsers();
    }

    private void loadRequests() {
        lblStatus.setText("");
        requestsModel.clear();
        for (FriendRequest r : requestService.getPendingForUser(loggedUser.getId())) {
            requestsModel.add(r);// adaugam toate cererile pending in tabel ale userului logat
        }
    }

    private void loadUsers() {
        lblSendStatus.setText("");
        usersModel.clear();
        for (User u : userService.getAllUsers()) {
            if (!u.getId().equals(loggedUser.getId())) {
                usersModel.add(u);// adaugam toti userii in list de useri, mai putin el insusi logat
            }
        }
    }

    @FXML
    public void handleSendRequest() {
        try {
            lblSendStatus.setText("");

            User to = listUsers.getSelectionModel().getSelectedItem();// selectam user la care trimitem cerere
            if (to == null) {
                lblSendStatus.setText("Selecteaza un user");
                return;
            }

            long reqId = System.currentTimeMillis();
            requestService.sendRequest(reqId, loggedUser.getId(), to.getId());//facem cererea

            lblSendStatus.setText("Cerere trimisa");

            loadRequests();

        } catch (RuntimeException ex) {
            lblSendStatus.setText("Eroare: " + ex.getMessage());
        }
    }

    @FXML
    public void handleAccept() {
        try {
            lblStatus.setText("");

            FriendRequest r = tableRequests.getSelectionModel().getSelectedItem();// alegem o cerere
            if (r == null) return;

            requestService.respondToRequest(r.getId(),true);// cream prietenia
            lblStatus.setText("Accepted");
            loadRequests();

        } catch (RuntimeException ex) {
            lblStatus.setText("Eroare: " + ex.getMessage());
        }
    }

    @FXML
    public void handleReject() {
        try {
            lblStatus.setText("");

            FriendRequest r = tableRequests.getSelectionModel().getSelectedItem();
            if (r == null) return;

            requestService.respondToRequest(r.getId(),false);
            lblStatus.setText("Rejected");
            loadRequests();//actualizam lista

        } catch (RuntimeException ex) {
            lblStatus.setText("Eroare: " + ex.getMessage());
        }
    }

    // observer: notificare
    @Override
    public void update(Event event, String message) {
        if (!"FRIEND_REQUEST_SENT".equals(message) &&
                !"FRIEND_REQUEST_UPDATED".equals(message)) return;

        loadRequests(); // refresh la cereri primite
    }
}
