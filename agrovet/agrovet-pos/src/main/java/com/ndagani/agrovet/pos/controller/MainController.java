package com.ndagani.agrovet.pos.controller;

import com.ndagani.agrovet.common.model.Role;
import com.ndagani.agrovet.pos.navigation.SceneManager;
import com.ndagani.agrovet.pos.session.UserSession;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.springframework.stereotype.Component;

@Component
public class MainController {

    @FXML
    private Label userLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Button sellButton;

    @FXML
    private Button stockButton;

    @FXML
    private Button syncButton;

    @FXML
    private Button backOfficeButton;

    @FXML
    private Button logoutButton;

    private final UserSession userSession;
    private final SceneManager sceneManager;

    public MainController(UserSession userSession, SceneManager sceneManager) {
        this.userSession = userSession;
        this.sceneManager = sceneManager;
    }

    @FXML
    public void initialize() {
        if (userSession.getCurrentUser() != null) {
            String fullName = userSession.getCurrentUser().getFullName();
            Role role = userSession.getRole();
            userLabel.setText(fullName + " (" + role + ")");
        } else {
            userLabel.setText("Not logged in");
        }

        applyRolePermissions();
    }

    private void applyRolePermissions() {
        Role role = userSession.getRole();

        boolean canSell = role == Role.CASHIER || role == Role.SUPERVISOR || role == Role.ADMIN;
        boolean canViewStock = role == Role.SUPERVISOR || role == Role.ADMIN;
        boolean canSync = role == Role.SUPERVISOR || role == Role.ADMIN;
        boolean canOpenBackOffice = role == Role.ADMIN;

        // Show all menu items but disable unauthorized ones.
        sellButton.setDisable(!canSell);
        stockButton.setDisable(!canViewStock);
        syncButton.setDisable(!canSync);
        backOfficeButton.setDisable(!canOpenBackOffice);
    }

    @FXML
    private void onSell(ActionEvent event) {
        sceneManager.showSaleWindow();
        statusLabel.setText("Sales screen opened.");
    }

    @FXML
    private void onViewStock(ActionEvent event) {
        statusLabel.setText("Stock view is not implemented yet.");
    }

    @FXML
    private void onSync(ActionEvent event) {
        statusLabel.setText("Head office synchronisation is not implemented yet.");
    }

    @FXML
    private void onOpenBackOffice(ActionEvent event) {
        statusLabel.setText("Back office launcher is not implemented yet.");
    }

    @FXML
    private void onLogout(ActionEvent event) {
        userSession.clear();
        Stage currentStage = (Stage) logoutButton.getScene().getWindow();
        Stage loginStage = new Stage();
        sceneManager.showLogin(loginStage);
        currentStage.close();
    }
}
