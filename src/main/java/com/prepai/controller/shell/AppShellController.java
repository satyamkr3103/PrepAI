package com.prepai.controller.shell;

import com.prepai.config.AppConfig;
import com.prepai.config.AppContext;
import com.prepai.controller.analytics.ProgressAnalyticsController;
import com.prepai.controller.BaseController;
import com.prepai.controller.attempts.PastAttemptsController;
import com.prepai.controller.dashboard.DashboardController;
import com.prepai.controller.mock.MockInterviewController;
import com.prepai.controller.practice.PracticeSetupController;
import com.prepai.controller.quiz.QuizResultsController;
import com.prepai.controller.review.AnswerReviewController;
import com.prepai.controller.settings.SettingsController;
import com.prepai.model.ReviewFilter;
import com.prepai.model.User;
import com.prepai.util.Icons;
import com.prepai.util.ScreenNavigator;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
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
    private SettingsController currentSettingsController;
    private MockInterviewController currentMockInterviewController;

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

        setupSidebarItemKeyboard(navDashboard);
        setupSidebarItemKeyboard(navPractice);
        setupSidebarItemKeyboard(navHistory);
        setupSidebarItemKeyboard(navAnalytics);
        setupSidebarItemKeyboard(navMock);
        setupSidebarItemKeyboard(navSettings);
        setupSidebarItemKeyboard(logoutButton);

        if (logoutButton != null) {
            SVGPath logoutIcon = Icons.create(Icons.IconType.LOGOUT, 16, "-color-sidebar-muted");
            logoutButton.setGraphic(logoutIcon);
        }
    }

    private void setupSidebarItemKeyboard(Button button) {
        if (button != null) {
            button.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ENTER || event.getCode() == KeyCode.SPACE) {
                    button.fire();
                    event.consume();
                }
            });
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
        if (currentSettingsController != null) {
            currentSettingsController.onDeactivate();
            currentSettingsController = null;
        }
        if (currentMockInterviewController != null) {
            currentMockInterviewController = null;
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
        showMockInterview();
    }

    @FXML
    public void onSettingsClick() {
        showSettings();
    }

    @FXML
    public void onLogoutClick() {
        handleLogout();
    }

    public void handleLogout() {
        deactivateCurrentViews();
        AppContext context = appContext != null ? appContext : AppContext.getInstance();
        if (context != null) {
            if (context.getSessionManager() != null) {
                context.getSessionManager().clear();
            }
            if (context.getNavigationState() != null) {
                context.getNavigationState().reset();
            }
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

    public void showMockInterview() {
        deactivateCurrentViews();
        setActiveNav(navMock);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/mock/mock-interview.fxml"));
            Parent root = loader.load();

            MockInterviewController controller = loader.getController();
            controller.setNavigator(navigator);
            controller.setAppShellController(this);
            controller.setAppContext(appContext != null ? appContext : AppContext.getInstance());
            this.currentMockInterviewController = controller;
            controller.onInit();

            setContent(root);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load mock-interview.fxml", e);
        }
    }

    public void showSettings() {
        deactivateCurrentViews();
        setActiveNav(navSettings);

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/settings/settings.fxml"));
            Parent root = loader.load();

            SettingsController controller = loader.getController();
            controller.setNavigator(navigator);
            controller.setAppShellController(this);
            controller.setAppContext(appContext != null ? appContext : AppContext.getInstance());
            this.currentSettingsController = controller;
            controller.onInit();

            setContent(root);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load settings.fxml", e);
        }
    }

    public SettingsController getCurrentSettingsController() {
        return currentSettingsController;
    }

    public MockInterviewController getCurrentMockInterviewController() {
        return currentMockInterviewController;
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
