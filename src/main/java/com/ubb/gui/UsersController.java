package com.ubb.gui;

import com.ubb.domain.*;
import com.ubb.service.UserService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;

public class UsersController {

    // filter
    @FXML private ComboBox<String> comboFilter;

    // table
    @FXML private TableView<User> tableUsers;
    @FXML private TableColumn<User, Long> colId;
    @FXML private TableColumn<User, String> colType;
    @FXML private TableColumn<User, String> colUsername;
    @FXML private TableColumn<User, String> colEmail;

    // add common
    @FXML private TextField txtId;
    @FXML private TextField txtUsername;
    @FXML private TextField txtEmail;
    @FXML private TextField txtPassword;
    @FXML private ComboBox<String> comboUserType;

    // add PERSON
    @FXML private TextField txtNume;
    @FXML private TextField txtPrenume;
    @FXML private TextField txtOcupatie;
    @FXML private TextField txtEmpatie;
    @FXML private TextField txtDataNasterii;

    // add DUCK
    @FXML private ComboBox<TipRata> comboTipRata;
    @FXML private TextField txtViteza;
    @FXML private TextField txtRezistenta;

    @FXML private Label lblStatus;

    private final ObservableList<User> allUsers = FXCollections.observableArrayList();
    private UserService userService;

    public void setServices(UserService userService) {
        this.userService = userService;
        loadUsers();
    }

    @FXML
    public void initialize() {
        // columns
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colUsername.setCellValueFactory(new PropertyValueFactory<>("username"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colType.setCellValueFactory(cell -> {
            User u = cell.getValue();
            String t = (u instanceof Duck) ? "DUCK" : "PERSON";
            return new SimpleStringProperty(t);
        });

        tableUsers.setItems(allUsers);

        // filter combobox
        comboFilter.setItems(FXCollections.observableArrayList("TOTI", "PERSON", "DUCK"));
        comboFilter.getSelectionModel().selectFirst();
        comboFilter.valueProperty().addListener((obs, o, n) -> applyFilter());

        // user type combobox for add
        comboUserType.setItems(FXCollections.observableArrayList("PERSON", "DUCK"));
        comboUserType.getSelectionModel().selectFirst();
        comboUserType.valueProperty().addListener((obs, o, n) -> updateAddFields());

        // duck tip
        comboTipRata.setItems(FXCollections.observableArrayList(TipRata.values()));
        comboTipRata.getSelectionModel().selectFirst();

        updateAddFields();
    }

    private void loadUsers() {
        allUsers.clear();
        for(User u: userService.getAllUsers()){
            allUsers.add(u);
        }
        applyFilter();
    }

    private void applyFilter() {
        String f = comboFilter.getValue();
        if (f == null || f.equals("TOTI")) {
            tableUsers.setItems(allUsers);
            return;
        }
        tableUsers.setItems(allUsers.filtered(u ->
                (f.equals("PERSON") && u instanceof Person) ||
                        (f.equals("DUCK") && u instanceof Duck)
        ));
    }

    private void updateAddFields() {
        boolean isPerson = "PERSON".equals(comboUserType.getValue());

        // PERSON enabled only for person
        txtNume.setDisable(!isPerson);
        txtPrenume.setDisable(!isPerson);
        txtOcupatie.setDisable(!isPerson);
        txtEmpatie.setDisable(!isPerson);
        txtDataNasterii.setDisable(!isPerson);

        // DUCK enabled only for duck
        comboTipRata.setDisable(isPerson);
        txtViteza.setDisable(isPerson);
        txtRezistenta.setDisable(isPerson);
    }

    @FXML
    public void handleAddUser() {
        if (userService == null) return;

        try {
            lblStatus.setText("");

            Long id = Long.parseLong(txtId.getText().trim());
            String username = txtUsername.getText().trim();
            String email = txtEmail.getText().trim();
            String password = txtPassword.getText().trim();
            String hashed = com.ubb.utils.PasswordUtils.md5(password);

            String type = comboUserType.getValue();

            if ("PERSON".equals(type)) {

                String nume = txtNume.getText().trim();
                String prenume = txtPrenume.getText().trim();
                String ocupatie = txtOcupatie.getText().trim();
                int empatie = Integer.parseInt(txtEmpatie.getText().trim());

                String dnText = txtDataNasterii.getText().trim();
                LocalDate dn = dnText.isEmpty() ? null : LocalDate.parse(dnText);

                Person p = new Person(id, username, email, hashed, nume, prenume, ocupatie, empatie, dn);
                userService.addUser(p);

            } else {
                // Duck concret in functie de tip
                TipRata tip = comboTipRata.getValue();
                double viteza = Double.parseDouble(txtViteza.getText().trim());
                double rez = Double.parseDouble(txtRezistenta.getText().trim());

                User d;
                if (tip == TipRata.SWIMMING) {
                    d = new SwimmingDuck(id, username, email, hashed, viteza, rez);
                } else if (tip == TipRata.FLYING) {
                    d = new FlyingDuck(id, username, email, hashed, viteza, rez);
                } else { // FLYING_AND_SWIMMING
                    d = new HybridDuck(id, username, email, hashed, viteza, rez);
                }

                userService.addUser(d);
            }

            loadUsers();
            handleClear();
            lblStatus.setText("OK");

        } catch (Exception ex) {
            lblStatus.setText("Eroare: " + ex.getMessage());
        }
    }

    @FXML
    public void handleDeleteUser() {
        if (userService == null) return;

        User selected = tableUsers.getSelectionModel().getSelectedItem();
        if (selected == null) return;

        try {
            userService.removeUser(selected.getId());
            loadUsers();
            lblStatus.setText("Deleted");
        } catch (Exception ex) {
            lblStatus.setText("Eroare: " + ex.getMessage());
        }
    }

    @FXML
    public void handleClear() {
        txtId.clear();
        txtUsername.clear();
        txtEmail.clear();
        txtPassword.clear();

        txtNume.clear();
        txtPrenume.clear();
        txtOcupatie.clear();
        txtEmpatie.clear();
        txtDataNasterii.clear();

        txtViteza.clear();
        txtRezistenta.clear();
    }
}
