package com.ndagani.agrovet.pos.controller;

import com.ndagani.agrovet.common.model.User;
import com.ndagani.agrovet.core.service.AuthService;
import com.ndagani.agrovet.pos.navigation.SceneManager;
import com.ndagani.agrovet.pos.session.UserSession;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class LoginController {

    private static final int MAX_FAILED_ATTEMPTS = 3;
    private static final int LOCKOUT_SECONDS = 30;

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    @FXML
    private Button loginButton;

    private final AuthService authService;
    private final UserSession userSession;
    private final SceneManager sceneManager;

    private int failedAttempts = 0;

    public LoginController(AuthService authService, UserSession userSession, SceneManager sceneManager) {
        this.authService = authService;
        this.userSession = userSession;
        this.sceneManager = sceneManager;
    }

    @FXML
    private void onLogin(ActionEvent event) {
        String username = usernameField.getText() == null ? "" : usernameField.getText().trim();
        String password = passwordField.getText() == null ? "" : passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Enter both username and password.");
            return;
        }

        try {
            Optional<User> authenticated = authService.login(username, password);
            if (authenticated.isPresent()) {
                failedAttempts = 0;
                userSession.setCurrentUser(authenticated.get());
                openMainWindow();
                return;
            }

            failedAttempts++;
            passwordField.clear();

            if (failedAttempts >= MAX_FAILED_ATTEMPTS) {
                lockLoginButton();
            } else {
                int remaining = MAX_FAILED_ATTEMPTS - failedAttempts;
                messageLabel.setText("Invalid username or password. " + remaining + " attempt(s) remaining.");
            }
        } catch (Exception e) {
            messageLabel.setText("Login failed: " + rootMessage(e));
        }
    }

    private String rootMessage(Throwable throwable) {
        Throwable current = throwable;
        while (current.getCause() != null && current.getCause() != current) {
            current = current.getCause();
        }
        String message = current.getMessage();
        return (message == null || message.isBlank()) ? current.getClass().getSimpleName() : message;
    }

    private void lockLoginButton() {
        loginButton.setDisable(true);
        messageLabel.setText("Too many failed attempts. Login disabled for " + LOCKOUT_SECONDS + " seconds.");

        PauseTransition pause = new PauseTransition(Duration.seconds(LOCKOUT_SECONDS));
        pause.setOnFinished(event -> {
            loginButton.setDisable(false);
            failedAttempts = 0;
            messageLabel.setText("You can try logging in again.");
        });
        pause.play();
    }

    private void openMainWindow() {
        Stage loginStage = (Stage) loginButton.getScene().getWindow();
        sceneManager.showMainAndClose(loginStage);
    }
}
