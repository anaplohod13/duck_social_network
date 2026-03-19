package com.ubb.gui;

import com.ubb.domain.Friendship;
import com.ubb.domain.User;
import com.ubb.service.CommunityService;
import com.ubb.service.FriendshipService;
import com.ubb.service.UserService;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class SocialController {

    @FXML private ComboBox<User> comboU1;
    @FXML private ComboBox<User> comboU2;

    @FXML private TableView<Friendship> tableFriendships;
    @FXML private TableColumn<Friendship, Long> colId1;
    @FXML private TableColumn<Friendship, Long> colId2;

    @FXML private Label lblStatus;

    private final ObservableList<Friendship> friendshipsModel = FXCollections.observableArrayList();

    private UserService userSrv;
    private FriendshipService friendSrv;
    private CommunityService commSrv;

    @FXML
    public void initialize() {
        // tabel prietenii
        colId1.setCellValueFactory(new PropertyValueFactory<>("id1"));
        colId2.setCellValueFactory(new PropertyValueFactory<>("id2"));
        tableFriendships.setItems(friendshipsModel);

        // combobox cu obiecte User: afisare frumoasa (id + displayName)
        comboU1.setCellFactory(cb -> new ListCell<>() {
            @Override protected void updateItem(User u, boolean empty) {
                super.updateItem(u, empty);
                setText(empty || u == null ? "" : (u.getId() + " | " + u.displayName()));
            }
        });
        comboU1.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(User u, boolean empty) {
                super.updateItem(u, empty);
                setText(empty || u == null ? "" : (u.getId() + " | " + u.displayName()));
            }
        });

        comboU2.setCellFactory(cb -> new ListCell<>() {
            @Override protected void updateItem(User u, boolean empty) {
                super.updateItem(u, empty);
                setText(empty || u == null ? "" : (u.getId() + " | " + u.displayName()));
            }
        });
        comboU2.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(User u, boolean empty) {
                super.updateItem(u, empty);
                setText(empty || u == null ? "" : (u.getId() + " | " + u.displayName()));
            }
        });

    }

    public void setServices(UserService u, FriendshipService f, CommunityService c) {
        this.userSrv = u;
        this.friendSrv = f;
        this.commSrv = c;

        loadUsersInCombos();
        loadFriendships();
    }

    private void loadUsersInCombos() {
        ObservableList<User> users = FXCollections.observableArrayList();

        for (User u : userSrv.getAllUsers()) {
            users.add(u);
        }
        comboU1.setItems(users);
        comboU2.setItems(users);

        if (!users.isEmpty()) {
            comboU1.getSelectionModel().selectFirst();
            comboU2.getSelectionModel().selectFirst();
        }
    }

    private void loadFriendships() {
        friendshipsModel.clear();
        friendSrv.getAllFriendships().forEach(friendshipsModel::add);
    }

    @FXML
    public void handleAddFriendship() {
        try {
            lblStatus.setText("");
            User a = comboU1.getValue();
            User b = comboU2.getValue();
            if (a == null || b == null) return;

            friendSrv.addFriendship(a.getId(), b.getId()); // service-ul tau face validarile :contentReference[oaicite:5]{index=5}
            loadFriendships();
            lblStatus.setText("Prietenie adaugata");
        } catch (RuntimeException ex) {
            lblStatus.setText("Eroare: " + ex.getMessage());
        }
    }

    @FXML
    public void handleRemoveFriendship() {
        try {
            lblStatus.setText("");
            User a = comboU1.getValue();
            User b = comboU2.getValue();
            if (a == null || b == null) return;

            friendSrv.removeFriendship(a.getId(), b.getId());
            loadFriendships();
            lblStatus.setText("Prietenie stearsa");
        } catch (RuntimeException ex) {
            lblStatus.setText("Eroare: " + ex.getMessage());
        }
    }

    @FXML
    public void handleCountCommunities() {
        try {
            int nr = commSrv.numberOfCommunities();
            lblStatus.setText("Comunitati: " + nr);
        } catch (RuntimeException ex) {
            lblStatus.setText("Eroare: " + ex.getMessage());
        }
    }

    @FXML
    public void handleMostSociable() {
        try {
            Set<Long> comp = commSrv.mostSociableCommunity();
            if (comp.isEmpty()) {
                lblStatus.setText("Nu exista comunitati");
                return;
            }

            // afisam in label lista de membri
            String members = comp.stream()
                    .map(id -> {
                        User u = userSrv.findUser(id);
                        return (u == null) ? ("" + id) : (id + ":" + u.displayName());
                    })
                    .collect(Collectors.joining(", "));

            lblStatus.setText("Cea mai sociabila: " + members);
        } catch (RuntimeException ex) {
            lblStatus.setText("Eroare: " + ex.getMessage());
        }
    }
}
