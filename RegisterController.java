package com.kpopticketing.controller;

import com.kpopticketing.service.AuthService;
import com.kpopticketing.service.exception.ServiceException;
import com.kpopticketing.util.AlertHelper;
import com.kpopticketing.util.SceneNavigator;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Halaman registrasi. Validasi dan penyimpanan akun ada di AuthService. */
public class RegisterController {

    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private PasswordField confirmPasswordField;

    private final AuthService authService = new AuthService();

    @FXML
    private void handleRegister() {
        try {
            authService.register(
                    nameField.getText(),
                    emailField.getText(),
                    passwordField.getText(),
                    confirmPasswordField.getText());

            AlertHelper.info("Berhasil", "Registrasi berhasil! Silakan login.");
            clearForm();

        } catch (ServiceException e) {
            AlertHelper.error("Registrasi gagal", e.getMessage());
        }
    }

    @FXML
    private void handleLoginPage() {
        SceneNavigator.goTo(nameField, "login-view", "Encore Tix - Login");
    }

    private void clearForm() {
        nameField.clear();
        emailField.clear();
        passwordField.clear();
        confirmPasswordField.clear();
    }
}