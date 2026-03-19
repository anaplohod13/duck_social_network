package com.ubb.gui;

import com.ubb.domain.Friendship;
import com.ubb.domain.User;
import com.ubb.repo.*;
import com.ubb.service.*;
import com.ubb.validators.FriendshipValidator;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainFx extends Application {
    private UserService userService;
    private final String url = "jdbc:postgresql://localhost:5432/ducksocial";
    private final String dbUser = "postgres";
    private final String dbPass = "ana05lia08";
    private final ExecutorService executor = Executors.newFixedThreadPool(4);// facem un thread pool de 4
    @Override
    public void start(Stage stage) throws Exception {
        Repository<Long, User> userRepo =
                new UserDbRepository(url, dbUser, dbPass);

        InMemoryFriendshipRepo friendshipRepo =
                new FriendshipDbRepository(url, dbUser, dbPass, new FriendshipValidator());

        userService = new UserService(userRepo, friendshipRepo);
        FriendshipService friendSrv = new FriendshipService(friendshipRepo,userRepo);
        FriendRequestDbRepository reqRepo = new FriendRequestDbRepository(url, dbUser, dbPass);
        FriendRequestService reqSrv = new FriendRequestService(reqRepo, userRepo, friendshipRepo, friendSrv);

        CommunityService commSrv = new CommunityService(userRepo, friendshipRepo);

        MessageDbRepository messageRepo = new MessageDbRepository(url, dbUser, dbPass, userRepo);
        MessageService messageService = new MessageService(messageRepo, userRepo);
        EventDbRepository eventRepo = new EventDbRepository(url, dbUser, dbPass, userRepo);
        EventService eventService = new EventService(eventRepo, userRepo, executor);
        FXMLLoader loader = new FXMLLoader(MainFx.class.getResource("/com/ubb/gui/LoginView.fxml"));
        Parent root = loader.load();

        LoginController ctrl = loader.getController();
        ctrl.setServices(userService, friendSrv, commSrv, messageService, reqSrv, eventService,stage);

        Scene scene = new Scene(root, 600, 400);
        stage.setTitle("Duck Social Network");
        stage.setScene(scene);
        stage.show();
    }
    @Override
    public void stop() {
        executor.shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
