package com.prepai;

import com.prepai.config.AppConfig;
import com.prepai.util.FontLoader;
import com.prepai.util.ScreenNavigator;
import com.prepai.util.ThemeManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.logging.Logger;

public class PrepAIApp extends Application {

    private static final Logger LOGGER = Logger.getLogger(PrepAIApp.class.getName());

    private boolean isDevMode = false;
    private ScreenNavigator navigator;
    private boolean showingAppShellInDev = false;

    @Override
    public void init() {
        isDevMode = getParameters().getRaw().contains("--dev")
                || getParameters().getUnnamed().contains("--dev");
        AppConfig.setDevMode(isDevMode);
        if (isDevMode) {
            LOGGER.info("=== PrepAI running in DEVELOPER MODE (--dev) ===");
            LOGGER.info("Shortcut: Ctrl+Shift+D -> Toggle Theme (Light / Dark)");
            LOGGER.info("Shortcut: Ctrl+Shift+S -> Toggle View (Sign In / AppShell)");
        }

        FontLoader.loadFonts();
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle(AppConfig.APP_NAME + " — " + AppConfig.APP_SUBTITLE);
        primaryStage.setMinWidth(AppConfig.MIN_WINDOW_WIDTH);
        primaryStage.setMinHeight(AppConfig.MIN_WINDOW_HEIGHT);
        primaryStage.setWidth(AppConfig.DEFAULT_WINDOW_WIDTH);
        primaryStage.setHeight(AppConfig.DEFAULT_WINDOW_HEIGHT);

        StackPane root = new StackPane();
        Scene scene = new Scene(root, AppConfig.DEFAULT_WINDOW_WIDTH, AppConfig.DEFAULT_WINDOW_HEIGHT);

        ThemeManager.applyTheme(scene, ThemeManager.Theme.LIGHT);

        navigator = new ScreenNavigator(scene);
        navigator.showFullScreen(ScreenNavigator.Screen.SIGN_IN);

        if (isDevMode) {
            setupDevShortcuts(scene);
        }

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void setupDevShortcuts(Scene scene) {
        KeyCombination toggleThemeCombo = new KeyCodeCombination(
                KeyCode.D, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN);
        KeyCombination toggleViewCombo = new KeyCodeCombination(
                KeyCode.S, KeyCombination.CONTROL_DOWN, KeyCombination.SHIFT_DOWN);

        scene.setOnKeyPressed(event -> {
            if (toggleThemeCombo.match(event)) {
                ThemeManager.toggleTheme(scene);
                LOGGER.info("Dev shortcut triggered: Theme toggled to " + ThemeManager.getCurrentTheme());
                event.consume();
            } else if (toggleViewCombo.match(event)) {
                showingAppShellInDev = !showingAppShellInDev;
                if (showingAppShellInDev) {
                    navigator.showAppShell();
                } else {
                    navigator.showFullScreen(ScreenNavigator.Screen.SIGN_IN);
                }
                LOGGER.info("Dev shortcut triggered: View toggled (Showing shell: " + showingAppShellInDev + ")");
                event.consume();
            }
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
