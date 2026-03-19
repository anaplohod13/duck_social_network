package com.ubb.gui;

import com.ubb.domain.User;
import com.ubb.service.*;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginController {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblStatus;

    private UserService userService;
    private MessageService messageService;
    private Stage stage;
    private FriendshipService friendshipService;
    private CommunityService communityService;
    private FriendRequestService friendRequestService;
    private EventService eventService;


    public void setServices(UserService userService,
                            FriendshipService friendshipService,
                            CommunityService communityService,
                            MessageService messageService,
                            FriendRequestService friendRequestService,
                            EventService eventService,
                            Stage stage){
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.communityService = communityService;
        this.messageService = messageService;
        this.friendRequestService=friendRequestService;
        this.eventService = eventService;
        this.stage = stage;
    }

    @FXML
    public void handleLogin() {
        try {
            lblStatus.setText("");

            String username = txtUsername.getText().trim();
            String password = txtPassword.getText().trim();

            if (username.isEmpty() || password.isEmpty()) {
                lblStatus.setText("Completeaza username si parola");
                return;
            }

            User logged = null;
            String hashed = com.ubb.utils.PasswordUtils.md5(password);

            for (User u : userService.getAllUsers()) {
                if (u.getUsername().equals(username) &&
                        u.getPassword().equals(hashed)) {
                    logged = u;
                    break;
                }
            }

            if (logged == null) {
                lblStatus.setText("Login esuat");
                return;
            }

            //deschidem fereastra noua de chat
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/ubb/gui/MainView.fxml")
            );
            Parent root = loader.load();

            MainController mainCtrl = loader.getController();
            mainCtrl.setServices(
                    userService,
                    friendshipService,
                    communityService,
                    messageService,
                    friendRequestService,
                    eventService,
                    logged
            );

            Stage chatStage = new Stage();
            chatStage.setScene(new Scene(root, 900, 550));
            chatStage.setTitle("Duck Chat - " + logged.getUsername());
            chatStage.show();

            // nu inchidem login
            // stage.close();

        } catch (Exception ex) {
            lblStatus.setText("Eroare: " + ex.getMessage());
        }
    }

}
