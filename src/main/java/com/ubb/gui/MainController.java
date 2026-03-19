package com.ubb.gui;

import com.ubb.domain.User;
import com.ubb.service.*;
import javafx.fxml.FXML;

public class MainController {

    @FXML private DucksController ducksViewController;
    @FXML private UsersController usersViewController;
    @FXML private SocialController socialViewController;
    @FXML private ChatController chatViewController;
    @FXML private FriendRequestsController requestsViewController;
    @FXML private EventsController eventsViewController;
    @FXML private ProfileController profileViewController;



    public void setServices(UserService userSrv,
                            FriendshipService friendSrv,
                            CommunityService commSrv,
                            MessageService msgSrv,
                            FriendRequestService reqSrv,EventService eventsSrv,
                            User loggedUser) {

        ducksViewController.setUserService(userSrv);
        usersViewController.setServices(userSrv);
        socialViewController.setServices(userSrv, friendSrv, commSrv);
        chatViewController.setServices(userSrv, msgSrv, loggedUser);
        requestsViewController.setServices(userSrv,reqSrv, loggedUser);
        eventsViewController.setServices(eventsSrv,loggedUser);
        profileViewController.setServices(userSrv, friendSrv,eventsSrv, loggedUser);


    }
}
