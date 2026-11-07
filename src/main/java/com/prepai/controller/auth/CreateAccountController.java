package com.prepai.controller.auth;

import com.prepai.config.AppContext;
import com.prepai.controller.BaseController;
import com.prepai.exception.AuthenticationException;
import com.prepai.exception.ValidationException;
import com.prepai.model.User;
import com.prepai.util.Icons;
import com.prepai.util.PasswordRules;
import com.prepai.util.ScreenNavigator;
import com.prepai.util.Validator;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.shape.SVGPath;

import java.util.logging.Level;
import java.util.logging.Logger;

public class CreateAccountController extends BaseController {

    private static final Logger LOGGER = Logger.getLogger(CreateAccountController.class.getName());

    @FXML private TextField fullNameField;
    @FXML private Label nameErrorLabel;
    @FXML private TextField emailField;
    @FXML private Label emailErrorLabel;
    @FXML private PasswordField passwordField;
    @FXML private TextField plainPasswordField;
    @FXML private Button togglePasswordButton;
    @FXML private Label passwordErrorLabel;

    @FXML private Label ruleLengthLabel;
    @FXML private StackPane ruleLengthIconContainer;
    @FXML private Label ruleDigitLabel;
    @FXML private StackPane ruleDigitIconContainer;
    @FXML private Label ruleUpperLabel;
    @FXML private StackPane ruleUpperIconContainer;

    @FXML private PasswordField confirmPasswordField;
    @FXML private TextField plainConfirmPasswordField;
    @FXML private Button toggleConfirmButton;
    @FXML private Label confirmErrorLabel;

    @FXML private Label authMessageLabel;
    @FXML private Button createAccountButton;

    private boolean isPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;

    @Override
    public void onInit() {
        if (plainPasswordField != null) {
            plainPasswordField.setVisible(false);
            plainPasswordField.setManaged(false);
        }
        if (plainConfirmPasswordField != null) {
            plainConfirmPasswordField.setVisible(false);
            plainConfirmPasswordField.setManaged(false);
        }
        clearAllErrors();

        if (fullNameField != null) {
            fullNameField.focusedProperty().addListener((obs, oldVal, newVal) -> {
                if (!newVal) {
                    validateNameInput();
                }
            });
            fullNameField.textProperty().addListener((obs, oldVal, newVal) -> {
                clearNameError();
                clearAuthMessage();
            });
            fullNameField.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ENTER) {
                    onCreateAccount();
                }
            });
            Platform.runLater(() -> fullNameField.requestFocus());
        }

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
                    onCreateAccount();
                }
            });
        }

        if (passwordField != null) {
            passwordField.textProperty().addListener((obs, oldVal, newVal) -> {
                if (!isPasswordVisible && plainPasswordField != null) {
                    plainPasswordField.setText(newVal);
                }
                updatePasswordChecklist(newVal);
                clearPasswordError();
                clearAuthMessage();
            });
            passwordField.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ENTER) {
                    onCreateAccount();
                }
            });
        }

        if (plainPasswordField != null) {
            plainPasswordField.textProperty().addListener((obs, oldVal, newVal) -> {
                if (isPasswordVisible && passwordField != null) {
                    passwordField.setText(newVal);
                }
                updatePasswordChecklist(newVal);
                clearPasswordError();
                clearAuthMessage();
            });
            plainPasswordField.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ENTER) {
                    onCreateAccount();
                }
            });
        }

        if (confirmPasswordField != null) {
            confirmPasswordField.textProperty().addListener((obs, oldVal, newVal) -> {
                if (!isConfirmPasswordVisible && plainConfirmPasswordField != null) {
                    plainConfirmPasswordField.setText(newVal);
                }
                clearConfirmError();
                clearAuthMessage();
            });
            confirmPasswordField.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ENTER) {
                    onCreateAccount();
                }
            });
        }

        if (plainConfirmPasswordField != null) {
            plainConfirmPasswordField.textProperty().addListener((obs, oldVal, newVal) -> {
                if (isConfirmPasswordVisible && confirmPasswordField != null) {
                    confirmPasswordField.setText(newVal);
                }
                clearConfirmError();
                clearAuthMessage();
            });
            plainConfirmPasswordField.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ENTER) {
                    onCreateAccount();
                }
            });
        }

        updatePasswordChecklist("");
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
    private void onToggleConfirmPassword() {
        isConfirmPasswordVisible = !isConfirmPasswordVisible;
        if (isConfirmPasswordVisible) {
            plainConfirmPasswordField.setText(confirmPasswordField.getText());
            plainConfirmPasswordField.setVisible(true);
            plainConfirmPasswordField.setManaged(true);
            confirmPasswordField.setVisible(false);
            confirmPasswordField.setManaged(false);
            toggleConfirmButton.setText("Hide");
            plainConfirmPasswordField.requestFocus();
            plainConfirmPasswordField.positionCaret(plainConfirmPasswordField.getText().length());
        } else {
            confirmPasswordField.setText(plainConfirmPasswordField.getText());
            confirmPasswordField.setVisible(true);
            confirmPasswordField.setManaged(true);
            plainConfirmPasswordField.setVisible(false);
            plainConfirmPasswordField.setManaged(false);
            toggleConfirmButton.setText("Show");
            confirmPasswordField.requestFocus();
            confirmPasswordField.positionCaret(confirmPasswordField.getText().length());
        }
    }

    @FXML
    private void onSignInClick() {
        if (navigator != null) {
            navigator.showFullScreen(ScreenNavigator.Screen.SIGN_IN);
        }
    }

    @FXML
    private void onCreateAccount() {
        clearAllErrors();

        String fullName = fullNameField != null ? fullNameField.getText() : "";
        String email = emailField != null ? emailField.getText() : "";
        String password = getActivePasswordText();
        String confirm = getActiveConfirmPasswordText();

        boolean hasError = false;

        if (fullName == null || fullName.trim().isEmpty()) {
            showNameError("Full name is required.");
            hasError = true;
        } else if (!Validator.isValidFullName(fullName)) {
            showNameError("Full name cannot exceed " + Validator.MAX_NAME_LENGTH + " characters.");
            hasError = true;
        }

        if (email == null || email.trim().isEmpty()) {
            showEmailError("Email address is required.");
            hasError = true;
        } else if (!Validator.isValidEmail(email)) {
            showEmailError("Enter a valid email address (e.g. student@university.edu).");
            hasError = true;
        }

        if (!PasswordRules.isValid(password)) {
            showPasswordError("Password does not meet the requirements below.");
            hasError = true;
        }

        if (confirm == null || confirm.isEmpty()) {
            showConfirmError("Please confirm your password.");
            hasError = true;
        } else if (!confirm.equals(password)) {
            showConfirmError("Passwords do not match.");
            hasError = true;
        }

        if (hasError) {
            return;
        }

        AppContext context = appContext != null ? appContext : AppContext.getInstance();

        Task<User> registerTask = new Task<>() {
            @Override
            protected User call() throws Exception {
                return context.getAuthService().register(fullName, email, password, confirm);
            }
        };

        registerTask.setOnRunning(e -> {
            if (createAccountButton != null) {
                createAccountButton.setDisable(true);
                createAccountButton.setText("Creating account…");
            }
        });

        registerTask.setOnSucceeded(e -> {
            if (createAccountButton != null) {
                createAccountButton.setDisable(false);
                createAccountButton.setText("Create account →");
            }
            User registeredUser = registerTask.getValue();
            context.getSessionManager().setCurrentUser(registeredUser);
            if (navigator != null) {
                navigator.showAppShell();
            }
        });

        registerTask.setOnFailed(e -> {
            if (createAccountButton != null) {
                createAccountButton.setDisable(false);
                createAccountButton.setText("Create account →");
            }
            Throwable ex = registerTask.getException();
            if (ex instanceof ValidationException valEx) {
                String field = valEx.getField();
                if ("name".equals(field)) {
                    showNameError(valEx.getMessage());
                } else if ("email".equals(field)) {
                    showEmailError(valEx.getMessage());
                } else if ("password".equals(field)) {
                    showPasswordError(valEx.getMessage());
                } else if ("confirm".equals(field)) {
                    showConfirmError(valEx.getMessage());
                } else {
                    showAuthMessage(valEx.getMessage());
                }
            } else if (ex instanceof AuthenticationException authEx) {
                showAuthMessage(authEx.getMessage());
            } else {
                LOGGER.log(Level.SEVERE, "Unexpected error during account registration", ex);
                showAuthMessage("Failed to create account. Please check your connection.");
            }
        });

        context.getAppExecutor().execute(registerTask);
    }

    private void updatePasswordChecklist(String password) {
        boolean hasLength = PasswordRules.hasMinLength(password);
        boolean hasDigit = PasswordRules.hasDigit(password);
        boolean hasUpper = PasswordRules.hasUppercase(password);

        updateChecklistItem(ruleLengthLabel, ruleLengthIconContainer, hasLength, "At least 8 characters");
        updateChecklistItem(ruleDigitLabel, ruleDigitIconContainer, hasDigit, "One number");
        updateChecklistItem(ruleUpperLabel, ruleUpperIconContainer, hasUpper, "One uppercase letter");
    }

    private void updateChecklistItem(Label label, StackPane container, boolean isValid, String text) {
        if (label != null) {
            label.setText(text);
            label.getStyleClass().removeAll("checklist-item-valid", "checklist-item-invalid");
            label.getStyleClass().add(isValid ? "checklist-item-valid" : "checklist-item-invalid");
        }
        if (container != null) {
            container.getChildren().clear();
            if (isValid) {
                SVGPath icon = Icons.create(Icons.IconType.CHECK, 14, "-color-success-ink");
                container.getChildren().add(icon);
            } else {
                SVGPath icon = Icons.create(Icons.IconType.CIRCLE_OUTLINE, 12, "-color-text-muted");
                container.getChildren().add(icon);
            }
        }
    }

    private String getActivePasswordText() {
        if (isPasswordVisible && plainPasswordField != null) {
            return plainPasswordField.getText();
        }
        return passwordField != null ? passwordField.getText() : "";
    }

    private String getActiveConfirmPasswordText() {
        if (isConfirmPasswordVisible && plainConfirmPasswordField != null) {
            return plainConfirmPasswordField.getText();
        }
        return confirmPasswordField != null ? confirmPasswordField.getText() : "";
    }

    private void validateNameInput() {
        if (fullNameField == null) {
            return;
        }
        String text = fullNameField.getText();
        if (text != null && !text.trim().isEmpty() && !Validator.isValidFullName(text)) {
            showNameError("Full name cannot exceed " + Validator.MAX_NAME_LENGTH + " characters.");
        } else {
            clearNameError();
        }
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

    private void showNameError(String msg) {
        if (nameErrorLabel != null) {
            nameErrorLabel.setText(msg);
            nameErrorLabel.setVisible(true);
            nameErrorLabel.setManaged(true);
        }
        if (fullNameField != null && !fullNameField.getStyleClass().contains("text-field-error")) {
            fullNameField.getStyleClass().add("text-field-error");
        }
    }

    private void clearNameError() {
        if (nameErrorLabel != null) {
            nameErrorLabel.setVisible(false);
            nameErrorLabel.setManaged(false);
        }
        if (fullNameField != null) {
            fullNameField.getStyleClass().remove("text-field-error");
        }
    }

    private void showEmailError(String msg) {
        if (emailErrorLabel != null) {
            emailErrorLabel.setText(msg);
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

    private void showPasswordError(String msg) {
        if (passwordErrorLabel != null) {
            passwordErrorLabel.setText(msg);
            passwordErrorLabel.setVisible(true);
            passwordErrorLabel.setManaged(true);
        }
    }

    private void clearPasswordError() {
        if (passwordErrorLabel != null) {
            passwordErrorLabel.setVisible(false);
            passwordErrorLabel.setManaged(false);
        }
    }

    private void showConfirmError(String msg) {
        if (confirmErrorLabel != null) {
            confirmErrorLabel.setText(msg);
            confirmErrorLabel.setVisible(true);
            confirmErrorLabel.setManaged(true);
        }
        if (confirmPasswordField != null && !confirmPasswordField.getStyleClass().contains("password-field-error")) {
            confirmPasswordField.getStyleClass().add("password-field-error");
        }
        if (plainConfirmPasswordField != null && !plainConfirmPasswordField.getStyleClass().contains("text-field-error")) {
            plainConfirmPasswordField.getStyleClass().add("text-field-error");
        }
    }

    private void clearConfirmError() {
        if (confirmErrorLabel != null) {
            confirmErrorLabel.setVisible(false);
            confirmErrorLabel.setManaged(false);
        }
        if (confirmPasswordField != null) {
            confirmPasswordField.getStyleClass().remove("password-field-error");
        }
        if (plainConfirmPasswordField != null) {
            plainConfirmPasswordField.getStyleClass().remove("text-field-error");
        }
    }

    private void showAuthMessage(String msg) {
        if (authMessageLabel != null) {
            authMessageLabel.setText(msg);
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

    private void clearAllErrors() {
        clearNameError();
        clearEmailError();
        clearPasswordError();
        clearConfirmError();
        clearAuthMessage();
    }
}

