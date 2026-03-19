package com.ubb.gui;

import com.ubb.domain.Event;
import com.ubb.domain.Message;
import com.ubb.domain.User;
import com.ubb.observer.Observer;
import com.ubb.service.MessageService;
import com.ubb.service.UserService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.ArrayList;
import java.util.List;

public class ChatController implements Observer {

    @FXML private ListView<User> listPartners;
    @FXML private ListView<Message> listMessages;

    @FXML private Label lblChatWith;
    @FXML private TextField txtMessage;
    @FXML private Label lblStatus;

    private UserService userService;
    private MessageService messageService;
    private User loggedUser;
    private User currentPartner;


    private final ObservableList<User> partnersModel = FXCollections.observableArrayList();
    private final ObservableList<Message> messagesModel = FXCollections.observableArrayList();

    public void setServices(UserService userService, MessageService messageService, User loggedUser) {
        this.userService = userService;
        this.messageService = messageService;
        this.loggedUser = loggedUser;

        initModels();
        loadPartners();
        messageService.addObserver(this);
    }

    private void initModels() {
        listPartners.setItems(partnersModel);
        listMessages.setItems(messagesModel);

        // afisare parteneri: id | Name
        listPartners.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(User u, boolean empty) {
                super.updateItem(u, empty);
                if (empty || u == null) setText("");
                else setText(u.getId() + " | " + u.displayName());
            }
        });

        // afisare mesaje
        listMessages.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Message m, boolean empty) {
                super.updateItem(m, empty);
                if (empty || m == null) {
                    setText("");
                } else {
                    String who = (m.getFrom().getId().equals(loggedUser.getId())) ? "EU" : m.getFrom().getUsername();
                    setText("[" + who + "] " + m.getDate() + " : " + m.getMessage());
                }
            }
        });

        // cand selectez partener, incarc conversatia
        listPartners.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                currentPartner = newV;
                loadConversation(newV);
            }
        });
    }

    private void loadPartners() {
        partnersModel.clear();

        for (User u : userService.getAllUsers()) {
            if (!u.getId().equals(loggedUser.getId())) {
                partnersModel.add(u);
            }
        }

        if (currentPartner != null) {
            for (User u : partnersModel) {
                if (u.getId().equals(currentPartner.getId())) {
                    listPartners.getSelectionModel().select(u);
                    break;
                }
            }
        }


        if (partnersModel.isEmpty()) {
            lblChatWith.setText("Nu exista alti useri");
            messagesModel.clear();
        }
    }


    private void loadConversation(User partner) {
        lblStatus.setText("");
        lblChatWith.setText("Chat cu: " + partner.displayName() + " (" + partner.getUsername() + ")");
        messagesModel.clear();

        List<Message> conv = messageService.getConversation(loggedUser.getId(), partner.getId());
        messagesModel.addAll(conv);
    }



    @FXML
    public void handleSend() {
        try {
            lblStatus.setText("");

            User partner = listPartners.getSelectionModel().getSelectedItem();
            if (partner == null) {
                lblStatus.setText("Selecteaza o conversatie");
                return;
            }
            currentPartner = partner;

            String text = txtMessage.getText().trim();
            if (text.isEmpty()) {
                lblStatus.setText("Mesaj gol");
                return;
            }

          // id generat
            long msgId = System.currentTimeMillis();

            List<Long> toIds = new ArrayList<>();
            toIds.add(partner.getId());

            messageService.sendMessage(msgId, loggedUser.getId(), toIds, text);

            txtMessage.clear();
            loadConversation(partner);
            loadPartners(); // ca sa apara partenerul daca era prima conversatie

        } catch (RuntimeException ex) {
            lblStatus.setText("Eroare: " + ex.getMessage());
        }
    }

    @Override
    public void update(Event event, String message) {
        if (!"MESSAGE_SENT".equals(message)) return;
        loadPartners();

        if (currentPartner != null) {
            loadConversation(currentPartner);
        }
    }

}
