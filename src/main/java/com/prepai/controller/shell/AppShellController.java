package com.prepai.controller.shell;

import com.prepai.config.AppConfig;
import com.prepai.controller.BaseController;
import com.prepai.util.Icons;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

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

    @FXML private Label userNameLabel;
    @FXML private Label userEmailLabel;
    @FXML private Button logoutButton;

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

        SVGPath logoutIcon = Icons.create(Icons.IconType.LOGOUT, 16, "-color-sidebar-muted");
        logoutButton.setGraphic(logoutIcon);
    }

    private void setIcon(Button button, Icons.IconType iconType) {
        if (button != null) {
            SVGPath icon = Icons.create(iconType, 16, "-color-sidebar-muted");
            button.setGraphic(icon);
        }
    }

    private void setupUserBlock() {
        if (AppConfig.isDevMode()) {
            if (userNameLabel != null) {
                userNameLabel.setText("Ananya Kumar");
            }
            if (userEmailLabel != null) {
                userEmailLabel.setText("ananya@university.edu");
            }
        } else {
            if (userNameLabel != null) {
                userNameLabel.setText("");
            }
            if (userEmailLabel != null) {
                userEmailLabel.setText("");
            }
        }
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
        if (navigator != null) {
            navigator.showFullScreen(com.prepai.util.ScreenNavigator.Screen.SIGN_IN);
        }
    }

    private void setActiveNav(Button activeButton) {
        Button[] buttons = {navDashboard, navPractice, navHistory, navAnalytics, navMock, navSettings};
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
