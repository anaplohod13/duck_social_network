package com.ubb.gui;

import com.ubb.domain.Duck;
import com.ubb.domain.TipRata;
import com.ubb.domain.User;
import com.ubb.repo.paging.Page;
import com.ubb.service.UserService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class DucksController {


    @FXML private ComboBox<TipRata> comboTip;
    @FXML private Pagination pagination;
    @FXML private TableView<Duck> tableDucks;
    @FXML private TableColumn<Duck, Long> colId;
    @FXML private TableColumn<Duck, String> colUsername;
    @FXML private TableColumn<Duck, TipRata> colTip;
    @FXML private TableColumn<Duck, Double> colViteza;
    @FXML private TableColumn<Duck, Double> colRezistenta;

    // --- modelul din GUI ---
    private final ObservableList<Duck> pageDucks = FXCollections.observableArrayList();


    private UserService userService;
    private final int pageSize = 5;    // pune cât vrei
    private int currentPage = 0;

    private boolean fxmlInitialized = false;

    @FXML
    public void initialize() {
        fxmlInitialized = true;
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colTip.setCellValueFactory(new PropertyValueFactory<>("tip"));
        colViteza.setCellValueFactory(new PropertyValueFactory<>("viteza"));
        colRezistenta.setCellValueFactory(new PropertyValueFactory<>("rezistenta"));


        tableDucks.setItems(pageDucks);


        comboTip.setItems(FXCollections.observableArrayList());
        comboTip.getItems().add(null);          // null = TOATE
        comboTip.getItems().addAll(TipRata.values());

        // afișam frumos "TOATE" in loc de null
        comboTip.setCellFactory(cb -> new ListCell<>() {
            @Override
            protected void updateItem(TipRata item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : (item == null ? "TOATE" : item.name()));
            }
        });
        comboTip.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(TipRata item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : (item == null ? "TOATE" : item.name()));
            }
        });

        // pornim pe TOATE
        comboTip.getSelectionModel().selectFirst();

        // listener: cand se schimba selectia filtram
        comboTip.valueProperty().addListener(
                (obs, oldVal, newVal) -> {currentPage = 0;
                    pagination.setCurrentPageIndex(0);
                    loadPage();}
        );

        pagination.currentPageIndexProperty().addListener((obs, oldVal, newVal) -> {
            currentPage = newVal.intValue();
            loadPage();
        });



        if (userService != null) {
            loadPage();
        }
    }

    public void setUserService(UserService userService) {
        this.userService = userService;

        if (fxmlInitialized) {
            currentPage = 0;
            pagination.setCurrentPageIndex(0);
            loadPage();
        }
    }

    private void loadPage() {
        if (userService == null) return;
        TipRata tip = comboTip.getValue();
        Page<Duck> p = userService.getDucksPage(currentPage, pageSize,tip);

        long total = p.getTotalCount();
        int totalPages = (int) ((total + pageSize - 1) / pageSize);
        pagination.setPageCount(Math.max(totalPages, 1));



        pageDucks.clear();

        pageDucks.addAll(p.getElements());

    }

}
