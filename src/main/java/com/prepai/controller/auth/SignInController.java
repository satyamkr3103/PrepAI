package com.prepai.controller.auth;

import com.prepai.config.AppContext;
import com.prepai.controller.BaseController;
import com.prepai.exception.AuthenticationException;
import com.prepai.exception.ValidationException;
import com.prepai.model.User;
import com.prepai.util.ScreenNavigator;
import com.prepai.util.ThemeManager;
import com.prepai.util.Validator;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;

import java.util.logging.Level;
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
        clearErrors();

        if (emailField != null) {
            emailField.focusedProperty().addListener((obs, oldVal, newVal) -> {
                if (!newVal) {
                    validateEmailInput();
                }
            });
            emailField.textProperty().addListener((obs, oldVal, newVal) -> {
                clearEmailError();
                clearAuthMessage();
            });
            emailField.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ENTER) {
                    onSignIn();
                }
            });
            Platform.runLater(() -> emailField.requestFocus());
        }

        if (passwordField != null) {
            passwordField.textProperty().addListener((obs, oldVal, newVal) -> {
                if (!isPasswordVisible && plainPasswordField != null) {
                    plainPasswordField.setText(newVal);
                }
                clearAuthMessage();
            });
            passwordField.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ENTER) {
                    onSignIn();
                }
            });
        }

        if (plainPasswordField != null) {
            plainPasswordField.textProperty().addListener((obs, oldVal, newVal) -> {
                if (isPasswordVisible && passwordField != null) {
                    passwordField.setText(newVal);
                }
                clearAuthMessage();
            });
            plainPasswordField.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ENTER) {
                    onSignIn();
                }
            });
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
            plainPasswordField.requestFocus();
            plainPasswordField.positionCaret(plainPasswordField.getText().length());
        } else {
            passwordField.setText(plainPasswordField.getText());
            passwordField.setVisible(true);
            passwordField.setManaged(true);
            plainPasswordField.setVisible(false);
            plainPasswordField.setManaged(false);
            togglePasswordButton.setText("Show");
            passwordField.requestFocus();
            passwordField.positionCaret(passwordField.getText().length());
        }
    }

    @FXML
    private void onSignIn() {
        clearAuthMessage();
        String email = emailField != null ? emailField.getText() : "";
        String password = getActivePasswordText();

        if (email == null || email.trim().isEmpty()) {
            showEmailError("Email address is required.");
            if (emailField != null) {
                emailField.requestFocus();
            }
            return;
        }

        if (!Validator.isValidEmail(email)) {
            showEmailError("Enter a valid email address (e.g. student@university.edu).");
            if (emailField != null) {
                emailField.requestFocus();
            }
            return;
        }

        if (password == null || password.isEmpty()) {
            showAuthMessage("Password cannot be empty.");
            if (isPasswordVisible && plainPasswordField != null) {
                plainPasswordField.requestFocus();
            } else if (passwordField != null) {
                passwordField.requestFocus();
            }
            return;
        }

        AppContext context = appContext != null ? appContext : AppContext.getInstance();

        Task<User> loginTask = new Task<>() {
            @Override
            protected User call() throws Exception {
                return context.getAuthService().login(email, password);
            }
        };

        loginTask.setOnRunning(e -> {
            if (signInButton != null) {
                signInButton.setDisable(true);
                signInButton.setText("Signing in…");
            }
        });

        loginTask.setOnSucceeded(e -> {
            if (signInButton != null) {
                signInButton.setDisable(false);
                signInButton.setText("Sign in →");
            }
            User user = loginTask.getValue();
            context.getSessionManager().setCurrentUser(user);
            try {
                java.util.Optional<String> themePref = context.getUserPreferenceDao().getTheme(user.getId());
                if (themePref.isPresent() && navigator != null && navigator.getMainScene() != null) {
                    ThemeManager.Theme theme = ThemeManager.Theme.valueOf(themePref.get().toUpperCase());
                    ThemeManager.applyTheme(navigator.getMainScene(), theme);
                }
            } catch (Exception ex) {
                LOGGER.log(Level.WARNING, "Failed to apply stored theme preference", ex);
            }

            if (navigator != null) {
                navigator.showAppShell();
            }
        });

        loginTask.setOnFailed(e -> {
            if (signInButton != null) {
                signInButton.setDisable(false);
                signInButton.setText("Sign in →");
            }
            Throwable ex = loginTask.getException();
            if (ex instanceof ValidationException valEx) {
                showAuthMessage(valEx.getMessage());
            } else if (ex instanceof AuthenticationException authEx) {
                showAuthMessage(authEx.getMessage());
            } else {
                LOGGER.log(Level.SEVERE, "Unexpected error during login", ex);
                showAuthMessage("Unable to sign in. Please verify your connection.");
            }
        });

        context.getAppExecutor().execute(loginTask);
    }

    @FXML
    private void onCreateAccountClick() {
        if (navigator != null) {
            navigator.showFullScreen(ScreenNavigator.Screen.CREATE_ACCOUNT);
        }
    }

    private String getActivePasswordText() {
        if (isPasswordVisible && plainPasswordField != null) {
            return plainPasswordField.getText();
        }
        return passwordField != null ? passwordField.getText() : "";
    }

    private void validateEmailInput() {
        if (emailField == null) {
            return;
        }
        String text = emailField.getText();
        if (text != null && !text.trim().isEmpty() && !Validator.isValidEmail(text)) {
            showEmailError("Enter a valid email address (e.g. student@university.edu).");
        } else {
            clearEmailError();
        }
    }

    private void showEmailError(String message) {
        if (emailErrorLabel != null) {
            emailErrorLabel.setText(message);
            emailErrorLabel.setVisible(true);
            emailErrorLabel.setManaged(true);
        }
        if (emailField != null && !emailField.getStyleClass().contains("text-field-error")) {
            emailField.getStyleClass().add("text-field-error");
        }
    }

    private void clearEmailError() {
        if (emailErrorLabel != null) {
            emailErrorLabel.setVisible(false);
            emailErrorLabel.setManaged(false);
        }
        if (emailField != null) {
            emailField.getStyleClass().remove("text-field-error");
        }
    }

    private void showAuthMessage(String message) {
        if (authMessageLabel != null) {
            authMessageLabel.setText(message);
            authMessageLabel.setVisible(true);
            authMessageLabel.setManaged(true);
        }
    }

    private void clearAuthMessage() {
        if (authMessageLabel != null) {
            authMessageLabel.setVisible(false);
            authMessageLabel.setManaged(false);
        }
    }

    private void clearErrors() {
        clearEmailError();
        clearAuthMessage();
    }
}
