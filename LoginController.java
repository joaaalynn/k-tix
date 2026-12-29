package com.kpopticketing.controller;

import com.kpopticketing.model.entity.User;
import com.kpopticketing.service.AuthService;
import com.kpopticketing.service.exception.ServiceException;
import com.kpopticketing.util.SceneNavigator;
import com.kpopticketing.util.Session;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Halaman login. Hanya mengurus tampilan; pemeriksaan akun ada di AuthService. */
public class LoginController {

    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label messageLabel;

    private final AuthService authService = new AuthService();

    @FXML
    private void handleLogin() {
        messageLabel.setText("");

        try {
            User user = authService.login(emailField.getText(), passwordField.getText());
            Session.login(user.getId(), user.getName());
            SceneNavigator.goTo(emailField, "dashboard-view",
                    "Encore Tix - Dashboard");
        } catch (ServiceException e) {
            messageLabel.setText(e.getMessage());
        }
    }

    @FXML
    private void handleRegisterPage() {
        SceneNavigator.goTo(emailField, "register-view",
                "Encore Tix - Register");
    }
}