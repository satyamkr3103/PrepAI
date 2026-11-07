package com.prepai.controller.auth;

import com.prepai.config.AppConfig;
import com.prepai.controller.BaseController;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.util.logging.Logger;

public class SignInController extends BaseController {

    private static final Logger LOGGER = Logger.getLogger(SignInController.class.getName());

    @FXML private TextField emailField;
    @FXML private Label emailErrorLabel;
    @FXML private PasswordField passwordField;
    @FXML private TextField plainPasswordField;
    @FXML private Button togglePasswordButton;
    @FXML private Label authMessageLabel;
    @FXML private Button signInButton;

    private boolean isPasswordVisible = false;

    @Override
    public void onInit() {
        if (plainPasswordField != null) {
            plainPasswordField.setVisible(false);
            plainPasswordField.setManaged(false);
        }
        if (emailErrorLabel != null) {
            emailErrorLabel.setVisible(false);
            emailErrorLabel.setManaged(false);
        }
        if (authMessageLabel != null) {
            authMessageLabel.setVisible(false);
            authMessageLabel.setManaged(false);
        }
    }

    @FXML
    private void onTogglePassword() {
        isPasswordVisible = !isPasswordVisible;
        if (isPasswordVisible) {
            plainPasswordField.setText(passwordField.getText());
            plainPasswordField.setVisible(true);
            plainPasswordField.setManaged(true);
            passwordField.setVisible(false);
            passwordField.setManaged(false);
            togglePasswordButton.setText("Hide");
        } else {
            passwordField.setText(plainPasswordField.getText());
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            plainPasswordField.setVisible(false);
            plainPasswordField.setManaged(false);
            togglePasswordButton.setText("Show");
        }
    }

    @FXML
    private void onSignIn() {
        if (AppConfig.isDevMode()) {
            LOGGER.info("Dev bypass: Navigating to AppShell");
            if (navigator != null) {
                navigator.showAppShell();
            }
        } else {
            LOGGER.info("Sign In clicked in normal launch mode. Real auth will activate in Phase 3.");
            if (authMessageLabel != null) {
                authMessageLabel.setText("Authentication will be activated in Phase 3. Pass --dev to bypass.");
                authMessageLabel.setVisible(true);
                authMessageLabel.setManaged(true);
            }
        }
    }

    @FXML
    private void onCreateAccountClick() {
        LOGGER.info("Create Account clicked");
    }
}
