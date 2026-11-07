package com.prepai.util;

import com.prepai.controller.BaseController;
import com.prepai.controller.shell.AppShellController;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class ScreenNavigator {

    private static final Logger LOGGER = Logger.getLogger(ScreenNavigator.class.getName());

    public enum Screen {
        SIGN_IN("/fxml/auth/sign-in.fxml"),
        APP_SHELL("/fxml/shell/app-shell.fxml");

        private final String fxmlPath;

        Screen(String fxmlPath) {
            this.fxmlPath = fxmlPath;
        }

        public String getFxmlPath() {
            return fxmlPath;
        }
    }

    private final Scene mainScene;
    private AppShellController appShellController;

    public ScreenNavigator(Scene mainScene) {
        this.mainScene = mainScene;
    }

    public void setAppShellController(AppShellController appShellController) {
        this.appShellController = appShellController;
    }

    public void showFullScreen(Screen screen) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(screen.getFxmlPath()));
            Parent root = loader.load();

            Object controller = loader.getController();
            if (controller instanceof BaseController baseController) {
                baseController.setNavigator(this);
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
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(Screen.APP_SHELL.getFxmlPath()));
            Parent root = loader.load();

            AppShellController shell = loader.getController();
            shell.setNavigator(this);
            shell.onInit();
            this.appShellController = shell;

            mainScene.setRoot(root);
            ThemeManager.setTheme(mainScene, ThemeManager.getCurrentTheme());
            LOGGER.info("Loaded AppShell");
        } catch (IOException e) {
            LOGGER.log(Level.SEVERE, "Failed to load AppShell", e);
        }
    }

    public AppShellController getAppShellController() {
        return appShellController;
    }
}
