package com.prepai.util;

import com.prepai.config.AppConfig;
import com.prepai.config.AppContext;
import com.prepai.controller.BaseController;
import com.prepai.controller.quiz.ActiveQuizController;
import com.prepai.controller.shell.AppShellController;
import com.prepai.model.QuizSession;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ScreenNavigator {

    private static final Logger LOGGER = Logger.getLogger(ScreenNavigator.class.getName());

    public enum Screen {
        SIGN_IN("/fxml/auth/sign-in.fxml", false),
        CREATE_ACCOUNT("/fxml/auth/create-account.fxml", false),
        APP_SHELL("/fxml/shell/app-shell.fxml", true),
        ACTIVE_QUIZ("/fxml/quiz/active-quiz.fxml", true);

        private final String fxmlPath;
        private final boolean authRequired;

        Screen(String fxmlPath, boolean authRequired) {
            this.fxmlPath = fxmlPath;
            this.authRequired = authRequired;
        }

        public String getFxmlPath() {
            return fxmlPath;
        }

        public boolean isAuthRequired() {
            return authRequired;
        }
    }

    private final Scene mainScene;
    private final AppContext appContext;
    private AppShellController appShellController;

    public ScreenNavigator(Scene mainScene) {
        this(mainScene, AppContext.getInstance());
    }

    public ScreenNavigator(Scene mainScene, AppContext appContext) {
        this.mainScene = mainScene;
        this.appContext = appContext;
    }

    public void setAppShellController(AppShellController appShellController) {
        this.appShellController = appShellController;
    }

    public void showFullScreen(Screen screen) {
        if (!isAuthorized(screen)) {
            LOGGER.warning("Access denied to " + screen + ": authentication required. Redirecting to SIGN_IN.");
            showFullScreen(Screen.SIGN_IN);
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(screen.getFxmlPath()));
            Parent root = loader.load();

            Object controller = loader.getController();
            if (controller instanceof BaseController baseController) {
                baseController.setNavigator(this);
                baseController.setAppContext(appContext);
                baseController.onInit();
            }

            mainScene.setRoot(root);
            ThemeManager.setTheme(mainScene, ThemeManager.getCurrentTheme());
            LOGGER.info("Switched to full screen: " + screen);
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load full screen: " + screen.getFxmlPath(), e);
        }
    }

    public void showAppShell() {
        if (!isAuthorized(Screen.APP_SHELL)) {
            LOGGER.warning("Access denied to AppShell: authentication required. Redirecting to SIGN_IN.");
            showFullScreen(Screen.SIGN_IN);
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(Screen.APP_SHELL.getFxmlPath()));
            Parent root = loader.load();

            AppShellController shell = loader.getController();
            shell.setNavigator(this);
            shell.setAppContext(appContext);
            shell.onInit();
            this.appShellController = shell;

            mainScene.setRoot(root);
            ThemeManager.setTheme(mainScene, ThemeManager.getCurrentTheme());
            LOGGER.info("Loaded AppShell");
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load AppShell", e);
        }
    }

    public void startActiveQuiz(QuizSession session) {
        if (!isAuthorized(Screen.ACTIVE_QUIZ)) {
            LOGGER.warning("Access denied to Active Quiz: authentication required. Redirecting to SIGN_IN.");
            showFullScreen(Screen.SIGN_IN);
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(Screen.ACTIVE_QUIZ.getFxmlPath()));
            Parent root = loader.load();

            ActiveQuizController quizController = loader.getController();
            quizController.setNavigator(this);
            quizController.setAppContext(appContext);
            quizController.onInit();
            quizController.initQuizSession(session);

            mainScene.setRoot(root);
            ThemeManager.setTheme(mainScene, ThemeManager.getCurrentTheme());
            LOGGER.info("Started Active Quiz with " + session.getTotalQuestions() + " questions");
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load Active Quiz screen", e);
        }
    }

    public boolean isAuthorized(Screen screen) {
        if (!screen.isAuthRequired()) {
            return true;
        }
        if (appContext != null && appContext.getSessionManager() != null && appContext.getSessionManager().isLoggedIn()) {
            return true;
        }
        return AppConfig.isDevMode();
    }

    public Scene getMainScene() {
        return mainScene;
    }

    public AppContext getAppContext() {
        return appContext;
    }

    public AppShellController getAppShellController() {
        return appShellController;
    }
}
