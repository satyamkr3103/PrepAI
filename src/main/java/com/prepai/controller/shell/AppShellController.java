package com.prepai.controller.shell;

import com.prepai.config.AppConfig;
import com.prepai.config.AppContext;
import com.prepai.controller.BaseController;
import com.prepai.controller.dashboard.DashboardController;
import com.prepai.controller.practice.PracticeSetupController;
import com.prepai.exception.DatabaseException;
import com.prepai.model.QuizAttempt;
import com.prepai.model.QuizSetup;
import com.prepai.model.User;
import com.prepai.util.DisplayFormat;
import com.prepai.util.Icons;
import com.prepai.util.ScreenNavigator;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;

import java.io.IOException;
import java.util.logging.Level;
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

    private DashboardController currentDashboardController;

    @Override
    public void onInit() {
        setupNavIcons();
        setupUserBlock();
        showDashboard();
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
        } else if (AppConfig.isDevMode()) {
            if (userNameLabel != null) {
                userNameLabel.setText("Ananya Kumar");
            }
            if (userEmailLabel != null) {
                userEmailLabel.setText("demo@example.com");
            }
            if (userInitialsLabel != null) {
                userInitialsLabel.setText("AK");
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
        }
    }

    @FXML
    public void onDashboardClick() {
        showDashboard();
    }

    @FXML
    public void onPracticeClick() {
        showPractice();
    }

    @FXML
    public void onHistoryClick() {
        showHistoryPlaceholder();
    }

    public void showPractice() {
        if (currentDashboardController != null) {
            currentDashboardController.deactivate();
        }
        setActiveNav(navPractice);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/practice/practice-setup.fxml"));
            Parent root = loader.load();

            PracticeSetupController controller = loader.getController();
            controller.setNavigator(navigator);
            controller.setAppContext(appContext != null ? appContext : AppContext.getInstance());
            controller.onInit();

            setContent(root);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load practice-setup.fxml", e);
        }
    }

    public void showPracticePlaceholder() {
        showPractice();
    }

    public void showResultsPlaceholder(int attemptId) {
        if (currentDashboardController != null) {
            currentDashboardController.deactivate();
        }
        setActiveNav(navHistory);

        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        context.getNavigationState().setLastAttemptId(attemptId);

        java.util.Optional<QuizAttempt> optAttempt;
        try {
            optAttempt = context.getQuizAttemptDao().findById(attemptId);
        } catch (DatabaseException e) {
            LOGGER.log(Level.SEVERE, "Failed to read saved attempt " + attemptId + " from database", e);
            optAttempt = java.util.Optional.empty();
        }

        VBox card = new VBox();
        card.getStyleClass().add("placeholder-card");
        card.setSpacing(16.0);
        card.setMaxWidth(500.0);
        card.setAlignment(Pos.CENTER);

        Label title = new Label("Quiz saved");
        title.getStyleClass().add("headline-md");

        Label attemptLabel = new Label("Attempt #" + attemptId);
        attemptLabel.getStyleClass().addAll("label-mono-sm", "text-muted");

        VBox statsBox = new VBox();
        statsBox.setSpacing(8.0);
        statsBox.setAlignment(Pos.CENTER);

        if (optAttempt.isPresent()) {
            QuizAttempt qa = optAttempt.get();
            Label scoreLabel = new Label("Score: " + DisplayFormat.percent(qa.getScorePercent()));
            scoreLabel.getStyleClass().add("headline-sm");

            Label breakdown = new Label(qa.getCorrectCount() + " correct · "
                    + qa.getWrongCount() + " incorrect · "
                    + qa.getUnansweredCount() + " unanswered");
            breakdown.getStyleClass().addAll("body-md", "text-muted");

            Label timeLabel = new Label("Time taken: " + DisplayFormat.duration(qa.getTimeTakenSeconds()));
            timeLabel.getStyleClass().addAll("label-mono-sm", "text-muted");

            statsBox.getChildren().addAll(scoreLabel, breakdown, timeLabel);
        } else {
            Label notFound = new Label("Attempt #" + attemptId + " saved successfully.");
            notFound.getStyleClass().add("body-md");
            statsBox.getChildren().add(notFound);
        }

        Button backButton = new Button("Back to dashboard");
        backButton.getStyleClass().add("btn-primary");
        backButton.setOnAction(e -> showDashboard());

        card.getChildren().addAll(title, attemptLabel, statsBox, backButton);

        StackPane wrapper = new StackPane(card);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setPadding(new Insets(48.0));
        setContent(wrapper);
    }

    @FXML
    public void onAnalyticsClick() {
        showAnalyticsPlaceholder();
    }

    @FXML
    public void onMockClick() {
        showMockPlaceholder();
    }

    @FXML
    public void onSettingsClick() {
        showSettingsPlaceholder();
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

    public void showDashboard() {
        if (currentDashboardController != null) {
            currentDashboardController.deactivate();
        }
        setActiveNav(navDashboard);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard/dashboard.fxml"));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.setNavigator(navigator);
            controller.setAppContext(appContext != null ? appContext : AppContext.getInstance());
            controller.setAppShellController(this);
            controller.onInit();

            this.currentDashboardController = controller;
            setContent(root);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load dashboard.fxml", e);
        }
    }

    public void showReviewPlaceholder(int attemptId) {
        if (currentDashboardController != null) {
            currentDashboardController.deactivate();
        }
        setActiveNav(null);

        Node node = createPlaceholderNode(
                "Answer Review",
                "Detailed question-by-question review for Attempt #" + attemptId + " will be activated in Phase 5.",
                "Review inspection view with question audit grid."
        );
        setContent(node);
    }

    public void showHistoryPlaceholder() {
        if (currentDashboardController != null) {
            currentDashboardController.deactivate();
        }
        setActiveNav(navHistory);

        Node node = createPlaceholderNode(
                "Past Attempts",
                "Attempt history filter and audit desk will be activated in Phase 5.",
                "Paginated attempt history with difficulty and score sorting."
        );
        setContent(node);
    }

    public void showAnalyticsPlaceholder() {
        if (currentDashboardController != null) {
            currentDashboardController.deactivate();
        }
        setActiveNav(navAnalytics);

        Node node = createPlaceholderNode(
                "Progress Analytics",
                "Accuracy trends, time metrics, and category breakdown will be activated in Phase 6.",
                "Category mastery analysis and multi-quiz comparison."
        );
        setContent(node);
    }

    public void showMockPlaceholder() {
        if (currentDashboardController != null) {
            currentDashboardController.deactivate();
        }
        setActiveNav(navMock);

        Node node = createPlaceholderNode(
                "Mock Interview",
                "AI-powered mock interview module is planned for a future release.",
                "Voice-enabled technical and HR interview simulation."
        );
        setContent(node);
    }

    public void showSettingsPlaceholder() {
        if (currentDashboardController != null) {
            currentDashboardController.deactivate();
        }
        setActiveNav(navSettings);

        Node node = createPlaceholderNode(
                "Settings",
                "User preferences and configuration panel will be activated in Phase 7.",
                "Theme switcher, profile details, and database diagnostic tools."
        );
        setContent(node);
    }

    private Node createPlaceholderNode(String title, String subtitle, String details) {
        VBox box = new VBox(16.0);
        box.setAlignment(Pos.CENTER);
        box.setMaxWidth(600.0);
        box.getStyleClass().add("card");
        box.setPadding(new Insets(36.0));

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("headline-md");

        Label subLabel = new Label(subtitle);
        subLabel.getStyleClass().add("body-md");
        subLabel.setWrapText(true);

        box.getChildren().addAll(titleLabel, subLabel);

        if (details != null && !details.isBlank()) {
            Label detailsLabel = new Label(details);
            detailsLabel.getStyleClass().addAll("body-sm", "text-muted");
            detailsLabel.setWrapText(true);
            box.getChildren().add(detailsLabel);
        }

        Button backBtn = new Button("← Back to Dashboard");
        backBtn.getStyleClass().add("btn-secondary");
        backBtn.setOnAction(e -> showDashboard());
        box.getChildren().add(backBtn);

        StackPane container = new StackPane(box);
        container.setPadding(new Insets(48.0));
        container.setAlignment(Pos.CENTER);
        return container;
    }

    private void setActiveNav(Button activeButton) {
        clearNavActive(navDashboard);
        clearNavActive(navPractice);
        clearNavActive(navHistory);
        clearNavActive(navAnalytics);
        clearNavActive(navMock);
        clearNavActive(navSettings);
        if (activeButton != null) {
            activeButton.getStyleClass().add("sidebar-nav-item-active");
        }
    }

    private void clearNavActive(Button button) {
        if (button != null) {
            button.getStyleClass().remove("sidebar-nav-item-active");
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

    public DashboardController getCurrentDashboardController() {
        return currentDashboardController;
    }
}