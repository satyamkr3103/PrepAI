package com.prepai.controller.shell;

import com.prepai.config.AppConfig;
import com.prepai.config.AppContext;
import com.prepai.controller.analytics.ProgressAnalyticsController;
import com.prepai.controller.BaseController;
import com.prepai.controller.attempts.PastAttemptsController;
import com.prepai.controller.dashboard.DashboardController;
import com.prepai.controller.practice.PracticeSetupController;
import com.prepai.controller.quiz.QuizResultsController;
import com.prepai.controller.review.AnswerReviewController;
import com.prepai.model.ReviewFilter;
import com.prepai.model.User;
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
    private QuizResultsController currentResultsController;
    private AnswerReviewController currentReviewController;
    private PastAttemptsController currentPastAttemptsController;
    private ProgressAnalyticsController currentAnalyticsController;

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
            SVGPath icon = Icons.create(iconType, 18, "-color-sidebar-muted");
            button.setGraphic(icon);
        }
    }

    public void setupUserBlock() {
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
                userNameLabel.setText("Demo User");
            }
            if (userEmailLabel != null) {
                userEmailLabel.setText("demo@example.com");
            }
            if (userInitialsLabel != null) {
                userInitialsLabel.setText("DU");
            }
        }
    }

    private void deactivateCurrentViews() {
        if (currentDashboardController != null) {
            currentDashboardController.deactivate();
            currentDashboardController = null;
        }
        if (currentResultsController != null) {
            currentResultsController.deactivate();
            currentResultsController = null;
        }
        if (currentReviewController != null) {
            currentReviewController.deactivate();
            currentReviewController = null;
        }
        if (currentPastAttemptsController != null) {
            currentPastAttemptsController.deactivate();
            currentPastAttemptsController = null;
        }
        if (currentAnalyticsController != null) {
            currentAnalyticsController.onDeactivate();
            currentAnalyticsController = null;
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
        showPastAttempts();
    }

    public void showPractice() {
        deactivateCurrentViews();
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

    public void showResults(int attemptId) {
        deactivateCurrentViews();
        setActiveNav(navHistory);

        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        context.getNavigationState().setLastAttemptId(attemptId);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/quiz/quiz-results.fxml"));
            Parent root = loader.load();

            QuizResultsController controller = loader.getController();
            controller.setNavigator(navigator);
            controller.setAppShellController(this);
            controller.setAppContext(context);
            this.currentResultsController = controller;
            controller.onInit(attemptId);

            setContent(root);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load quiz-results.fxml", e);
        }
    }

    public void showReview(int attemptId, int position, ReviewFilter filter) {
        deactivateCurrentViews();
        setActiveNav(navHistory);

        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        context.getNavigationState().setTargetAttemptId(attemptId);
        context.getNavigationState().setStartPosition(position);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/quiz/answer-review.fxml"));
            Parent root = loader.load();

            AnswerReviewController controller = loader.getController();
            controller.setNavigator(navigator);
            controller.setAppShellController(this);
            controller.setAppContext(context);
            this.currentReviewController = controller;
            controller.onInit(attemptId, position, filter);

            setContent(root);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load answer-review.fxml", e);
        }
    }

    public void showPastAttempts() {
        deactivateCurrentViews();
        setActiveNav(navHistory);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/attempts/past-attempts.fxml"));
            Parent root = loader.load();

            PastAttemptsController controller = loader.getController();
            controller.setNavigator(navigator);
            controller.setAppShellController(this);
            controller.setAppContext(appContext != null ? appContext : AppContext.getInstance());
            this.currentPastAttemptsController = controller;
            controller.onInit();

            setContent(root);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load past-attempts.fxml", e);
        }
    }

    @FXML
    public void onAnalyticsClick() {
        showAnalytics();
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
        deactivateCurrentViews();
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

    public void showAnalytics() {
        deactivateCurrentViews();
        setActiveNav(navAnalytics);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/analytics/analytics.fxml"));
            Parent root = loader.load();

            ProgressAnalyticsController controller = loader.getController();
            controller.setNavigator(navigator);
            controller.setAppShellController(this);
            controller.setAppContext(appContext != null ? appContext : AppContext.getInstance());
            this.currentAnalyticsController = controller;
            controller.onInit();

            setContent(root);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load analytics.fxml", e);
        }
    }

    public ProgressAnalyticsController getCurrentAnalyticsController() {
        return currentAnalyticsController;
    }

    public void showMockPlaceholder() {
        deactivateCurrentViews();
        setActiveNav(navMock);

        Node node = createPlaceholderNode(
                "Mock Interview",
                "AI-powered mock interviews are planned for a future release.",
                "Voice-enabled technical and HR interview simulation."
        );
        setContent(node);
    }

    public void showSettingsPlaceholder() {
        deactivateCurrentViews();
        setActiveNav(navSettings);

        Node node = createPlaceholderNode(
                "Settings",
                "Application preferences and account management will be activated in Phase 7.",
                "Password changes, theme selection, and profile configuration."
        );
        setContent(node);
    }

    private Node createPlaceholderNode(String title, String subtitle, String details) {
        VBox card = new VBox();
        card.getStyleClass().add("placeholder-card");
        card.setSpacing(12.0);
        card.setMaxWidth(480.0);
        card.setAlignment(Pos.CENTER);

        Label titleLabel = new Label(title);
        titleLabel.getStyleClass().add("headline-md");

        Label subLabel = new Label(subtitle);
        subLabel.getStyleClass().addAll("body-md", "text-muted");
        subLabel.setWrapText(true);

        Label detailLabel = new Label(details);
        detailLabel.getStyleClass().addAll("label-mono-sm", "text-muted");
        detailLabel.setWrapText(true);

        card.getChildren().addAll(titleLabel, subLabel, detailLabel);

        StackPane wrapper = new StackPane(card);
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setPadding(new Insets(48.0));
        return wrapper;
    }

    private void setActiveNav(Button activeButton) {
        Button[] navButtons = {navDashboard, navPractice, navHistory, navAnalytics, navMock, navSettings};
        for (Button btn : navButtons) {
            if (btn != null) {
                btn.getStyleClass().remove("sidebar-nav-item-active");
                setNavIconColor(btn, "-color-sidebar-muted");
            }
        }
        if (activeButton != null) {
            activeButton.getStyleClass().add("sidebar-nav-item-active");
            setNavIconColor(activeButton, "-color-sidebar-text");
        }
    }

    private void setNavIconColor(Button button, String colorToken) {
        if (button.getGraphic() instanceof SVGPath svg) {
            svg.setStyle("-fx-fill: " + colorToken + ";");
        }
    }

    public void setContent(Node node) {
        if (contentArea != null) {
            contentArea.getChildren().setAll(node);
        }
    }

    public DashboardController getCurrentDashboardController() {
        return currentDashboardController;
    }

    public QuizResultsController getCurrentResultsController() {
        return currentResultsController;
    }

    public AnswerReviewController getCurrentReviewController() {
        return currentReviewController;
    }

    public PastAttemptsController getCurrentPastAttemptsController() {
        return currentPastAttemptsController;
    }
}
