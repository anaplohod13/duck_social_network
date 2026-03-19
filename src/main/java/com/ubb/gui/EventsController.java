package com.ubb.gui;

import com.ubb.domain.Event;
import com.ubb.domain.RaceEvent;
import com.ubb.domain.User;
import com.ubb.observer.Observer;
import com.ubb.service.EventService;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class EventsController implements Observer {

    @FXML private TableView<Event> tableEvents;
    @FXML private TableColumn<Event, Long> colId;
    @FXML private TableColumn<Event, String> colName;

    @FXML private Label lblSelected;
    @FXML private TextField txtBalize;
    @FXML private Label lblStatus;
    @FXML private ListView<String> listLog;
    private final ObservableList<String> logModel = FXCollections.observableArrayList();


    private EventService eventService;
    private User loggedUser;
    private final ObservableList<Event> model = FXCollections.observableArrayList();
    private boolean fxmlInitialized = false;

    @FXML
    public void initialize() {
        fxmlInitialized = true;


        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        tableEvents.setItems(model);
        listLog.setItems(logModel);


        tableEvents.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV == null) {
                lblSelected.setText("Selecteaza un event");
            } else {
                // afisam si M aici (fara coloana, fara beans)
                if (newV instanceof RaceEvent re) {
                    lblSelected.setText("Event: " + re.getName() + " | M=" + re.getM());
                } else {
                    lblSelected.setText("Event: " + newV.getName());
                }
            }
        });
    }

    public void setServices(EventService eventService,User loggedUser) {
        this.eventService = eventService;
        this.loggedUser = loggedUser;

        eventService.addObserver(this);//abonam la service
        if (fxmlInitialized) loadEvents();
    }

    private void loadEvents() {
        model.clear();
        for (Event e : eventService.getAllEvents()) {
            model.add(e);
        }
    }

    @FXML
    public void handleStartEvent() {
        lblStatus.setText("");

        Event e = tableEvents.getSelectionModel().getSelectedItem();
        if (e == null) {
            lblStatus.setText("Selecteaza un event");
            return;
        }

        // pentru RaceEvent ne trebuie balize
        int[] balize = parseBalize(txtBalize.getText().trim());

        lblStatus.setText("Running...");
        eventService.startEventAsync(e.getId(), balize)
                .thenRun(() -> Platform.runLater(() -> lblStatus.setText("Finished")))
                .exceptionally(ex -> {
                    Platform.runLater(() -> lblStatus.setText("Eroare: " + ex.getMessage()));
                    return null;
                });
    }
    @FXML
    public void handleSubscribe() {
        lblStatus.setText("");

        Event e = tableEvents.getSelectionModel().getSelectedItem();
        if (e == null) {
            lblStatus.setText("Selecteaza un event");
            return;
        }

        try {
            eventService.subscribeUser(e.getId(), loggedUser.getId());
            lblStatus.setText("Subscribed la " + e.getName());

            // refresh
            loadEvents();

        } catch (RuntimeException ex) {
            lblStatus.setText("Eroare: " + ex.getMessage());
        }
    }


    private int[] parseBalize(String text) {
        if (text.isEmpty()) return new int[0];
        String[] parts = text.split("\\s+");
        int[] v = new int[parts.length];
        for (int i = 0; i < parts.length; i++) v[i] = Integer.parseInt(parts[i]);
        return v;
    }
    private boolean isSubscribedById(Event ev, Long userId) {
        for (User u : ev.getSubscribers()) {
            if (u.getId().equals(userId)) return true;
        }
        return false;
    }


    @Override
    public void update(Event ev, String message) {
        if (ev == null) return;

        // doar daca userul logat e abonat la event
        if (!isSubscribedById(ev, loggedUser.getId())) return;


        logModel.add(message + " : " + ev.getName());


    }

}
