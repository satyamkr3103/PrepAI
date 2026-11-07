package com.prepai;

import com.prepai.config.AppConfig;
import com.prepai.config.AppContext;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.DatabaseException;
import com.prepai.util.FontLoader;
import com.prepai.util.ScreenNavigator;
import com.prepai.util.ThemeManager;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.util.logging.Level;
import java.util.logging.Logger;

public class PrepAIApp extends Application {

    private static final Logger LOGGER = Logger.getLogger(PrepAIApp.class.getName());

    private boolean isDevMode = false;
    private boolean isSnapshotMode = false;
    private ScreenNavigator navigator;
    private boolean showingAppShellInDev = false;
    private String databaseInitErrorMessage = null;

    @Override
    public void init() {
        java.util.List<String> tokens = new java.util.ArrayList<>();
        for (String r : getParameters().getRaw()) {
            for (String part : r.split("\\s+")) {
                String clean = part.replace("'", "").replace("\"", "").trim();
                if (!clean.isEmpty()) {
                    tokens.add(clean);
                }
            }
        }
        for (String r : getParameters().getUnnamed()) {
            for (String part : r.split("\\s+")) {
                String clean = part.replace("'", "").replace("\"", "").trim();
                if (!clean.isEmpty()) {
                    tokens.add(clean);
                }
            }
        }

        isSnapshotMode = tokens.contains("--snapshot");
        isDevMode = isSnapshotMode || tokens.contains("--dev");
        AppConfig.setDevMode(isDevMode);
        if (isDevMode) {
            LOGGER.info("=== PrepAI running in DEVELOPER MODE (--dev) ===");
            LOGGER.info("Shortcut: Ctrl+Shift+D -> Toggle Theme (Light / Dark)");
            LOGGER.info("Shortcut: Ctrl+Shift+S -> Toggle View (Sign In / AppShell)");

            for (String token : tokens) {
                if (token.startsWith("--seconds-per-question=")) {
                    try {
                        int sec = Integer.parseInt(token.substring("--seconds-per-question=".length()).trim());
                        if (sec > 0) {
                            AppConfig.setDevSecondsPerQuestion(sec);
                            LOGGER.info("DEV: seconds per question = " + sec);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }

        FontLoader.loadFonts();

        try {
            DatabaseManager dbManager = DatabaseManager.getInstance();
            dbManager.initialize();
            int qCount = dbManager.getQuestionCount();
            int cCount = dbManager.getCategoryCount();
            LOGGER.info("Database ready: " + qCount + " questions in " + cCount + " categories");

            boolean isSeedDemo = tokens.contains("--seed-demo");
            if (isSeedDemo) {
                com.prepai.database.DemoDataSeeder.seed(AppContext.getInstance());
            }
        } catch (DatabaseException e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize SQLite database", e);
            databaseInitErrorMessage = e.getMessage();
        }
    }

    @Override
    public void start(Stage primaryStage) {
        if (isSnapshotMode) {
            com.prepai.util.DevSnapshot.run(primaryStage);
            return;
        }

        if (databaseInitErrorMessage != null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("PrepAI Database Error");
            alert.setHeaderText("Database Initialization Failed");
            alert.setContentText("PrepAI could not start because the local database failed to initialize.\n\n"
                    + databaseInitErrorMessage);
            alert.showAndWait();
            Platform.exit();
            return;
        }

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

    @Override
    public void stop() {
        AppContext.getInstance().shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
