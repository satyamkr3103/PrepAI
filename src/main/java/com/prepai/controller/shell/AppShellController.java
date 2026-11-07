package com.prepai.controller.shell;

import com.prepai.config.AppConfig;
import com.prepai.config.AppContext;
import com.prepai.controller.BaseController;
import com.prepai.model.User;
import com.prepai.util.Icons;
import com.prepai.util.ScreenNavigator;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

import java.time.LocalTime;
import java.util.logging.Logger;

public class AppShellController extends BaseController {

    private static final Logger LOGGER = Logger.getLogger(AppShellController.class.getName());

    @FXML private VBox sidebar;
    @FXML private StackPane contentArea;

    @FXML private Button navDashboard;
    @FXML private Button navPractice;
    @FXML private Button navHistory;
    @FXML private Button navAnalytics;
    @FXML private Button navMock;
    @FXML private Button navSettings;

    @FXML private Label userInitialsLabel;
    @FXML private Label userNameLabel;
    @FXML private Label userEmailLabel;
    @FXML private Button logoutButton;

    @FXML private Label greetingLabel;
    @FXML private HBox statsCardsContainer;
    @FXML private VBox devNoticeBox;

    @Override
    public void onInit() {
        setupNavIcons();
        setupUserBlock();
        setupDevContent();
    }

    private void setupNavIcons() {
        setIcon(navDashboard, Icons.IconType.DASHBOARD);
        setIcon(navPractice, Icons.IconType.PRACTICE);
        setIcon(navHistory, Icons.IconType.HISTORY);
        setIcon(navAnalytics, Icons.IconType.ANALYTICS);
        setIcon(navMock, Icons.IconType.MOCK_INTERVIEW);
        setIcon(navSettings, Icons.IconType.SETTINGS);

        if (logoutButton != null) {
            SVGPath logoutIcon = Icons.create(Icons.IconType.LOGOUT, 16, "-color-sidebar-muted");
            logoutButton.setGraphic(logoutIcon);
        }
    }

    private void setIcon(Button button, Icons.IconType iconType) {
        if (button != null) {
            SVGPath icon = Icons.create(iconType, 16, "-color-sidebar-muted");
            button.setGraphic(icon);
        }
    }

    private void setupUserBlock() {
        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        User currentUser = context != null && context.getSessionManager() != null
                ? context.getSessionManager().getCurrentUser()
                : null;

        if (currentUser != null) {
            if (userNameLabel != null) {
                userNameLabel.setText(currentUser.getFullName());
            }
            if (userEmailLabel != null) {
                userEmailLabel.setText(currentUser.getEmail());
            }
            if (userInitialsLabel != null) {
                userInitialsLabel.setText(currentUser.getInitials());
            }
            if (greetingLabel != null) {
                greetingLabel.setText(computeGreeting(currentUser.getFirstName()));
            }
        } else if (AppConfig.isDevMode()) {
            if (userNameLabel != null) {
                userNameLabel.setText("Ananya Kumar");
            }
            if (userEmailLabel != null) {
                userEmailLabel.setText("ananya@university.edu");
            }
            if (userInitialsLabel != null) {
                userInitialsLabel.setText("AK");
            }
            if (greetingLabel != null) {
                greetingLabel.setText(computeGreeting("Ananya"));
            }
        } else {
            if (userNameLabel != null) {
                userNameLabel.setText("");
            }
            if (userEmailLabel != null) {
                userEmailLabel.setText("");
            }
            if (userInitialsLabel != null) {
                userInitialsLabel.setText("--");
            }
            if (greetingLabel != null) {
                greetingLabel.setText(computeGreeting(""));
            }
        }
    }

    private String computeGreeting(String firstName) {
        int hour = LocalTime.now().getHour();
        String salutation;
        if (hour < 12) {
            salutation = "Good morning";
        } else if (hour < 17) {
            salutation = "Good afternoon";
        } else {
            salutation = "Good evening";
        }

        if (firstName != null && !firstName.trim().isEmpty()) {
            return salutation + ", " + firstName.trim() + ".";
        }
        return salutation + ".";
    }

    private void setupDevContent() {
        if (!AppConfig.isDevMode()) {
            if (statsCardsContainer != null) {
                statsCardsContainer.setVisible(false);
                statsCardsContainer.setManaged(false);
            }
            if (devNoticeBox != null) {
                devNoticeBox.setVisible(false);
                devNoticeBox.setManaged(false);
            }
        }
    }

    @FXML
    private void onDashboardClick() {
        setActiveNav(navDashboard);
    }

    @FXML
    private void onPracticeClick() {
        setActiveNav(navPractice);
    }

    @FXML
    private void onHistoryClick() {
        setActiveNav(navHistory);
    }

    @FXML
    private void onAnalyticsClick() {
        setActiveNav(navAnalytics);
    }

    @FXML
    private void onMockClick() {
        setActiveNav(navMock);
    }

    @FXML
    private void onSettingsClick() {
        setActiveNav(navSettings);
    }

    @FXML
    private void onLogoutClick() {
        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        if (context != null && context.getSessionManager() != null) {
            context.getSessionManager().clear();
        }
        if (navigator != null) {
            navigator.showFullScreen(ScreenNavigator.Screen.SIGN_IN);
        }
    }

    private void setActiveNav(Button activeButton) {
        Button[] buttons = new Button[]{navDashboard, navPractice, navHistory, navAnalytics, navMock, navSettings};
        for (Button btn : buttons) {
            if (btn != null) {
                btn.getStyleClass().remove("sidebar-nav-item-active");
            }
        }
        if (activeButton != null) {
            activeButton.getStyleClass().add("sidebar-nav-item-active");
        }
    }

    public void setContent(Node node) {
        if (contentArea != null) {
            contentArea.getChildren().setAll(node);
        }
    }

    public StackPane getContentArea() {
        return contentArea;
    }
}
