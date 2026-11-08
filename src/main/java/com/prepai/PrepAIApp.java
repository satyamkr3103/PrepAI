package com.prepai;

import com.prepai.config.AppConfig;
import com.prepai.config.AppContext;
import com.prepai.config.LaunchOptions;
import com.prepai.database.DatabaseManager;
import com.prepai.exception.DatabaseException;
import com.prepai.model.Theme;
import com.prepai.util.ErrorReporter;
import com.prepai.util.FontLoader;
import com.prepai.util.LoggingConfig;
import com.prepai.util.ScreenNavigator;
import com.prepai.util.ThemeManager;
import com.prepai.util.WindowSizing;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.File;
import java.io.InputStream;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PrepAIApp extends Application {

    private static final Logger LOGGER = Logger.getLogger(PrepAIApp.class.getName());

    private ScreenNavigator navigator;
    private ErrorReporter errorReporter;
    private String databaseInitErrorMessage = null;
    private String databaseFolder = null;

    @Override
    public void init() {
        this.errorReporter = new ErrorReporter(Clock.systemUTC(), message -> {
            try {
                Platform.runLater(() -> {
                    Alert alert = new Alert(Alert.AlertType.ERROR);
                    alert.setTitle(AppConfig.APP_NAME);
                    alert.setHeaderText(null);
                    alert.setContentText(message);
                    alert.showAndWait();
                });
            } catch (IllegalStateException ignored) {
            }
        });

        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            LOGGER.log(Level.SEVERE, "Uncaught exception on thread: " + thread.getName(), throwable);
            errorReporter.report(throwable);
        });

        List<String> tokens = new ArrayList<>();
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

        LaunchOptions options = LaunchOptions.parse(tokens.toArray(new String[0]));
        AppConfig.init(options);

        LoggingConfig.configureFileLogging();

        FontLoader.loadFonts();

        String rawDbPath = options.dbPath() != null && !options.dbPath().isBlank() ? options.dbPath() : DatabaseManager.getDefaultDbPath();
        File dbFile = new File(rawDbPath).getAbsoluteFile();
        databaseFolder = dbFile.getParentFile() != null ? dbFile.getParentFile().getAbsolutePath() : dbFile.getAbsolutePath();

        try {
            if (options.dbPath() != null && !options.dbPath().isBlank()) {
                DatabaseManager.setInstance(new DatabaseManager(options.dbPath()));
            }
            DatabaseManager dbManager = DatabaseManager.getInstance();
            dbManager.initialize();
            int qCount = dbManager.getQuestionCount();
            int cCount = dbManager.getCategoryCount();
            LOGGER.info("Database ready: " + qCount + " questions in " + cCount + " categories");

            if (options.isSeedDemo()) {
                com.prepai.database.DemoDataSeeder.seed(AppContext.getInstance());
            }
        } catch (DatabaseException e) {
            LOGGER.log(Level.SEVERE, "Failed to initialize SQLite database", e);
            databaseInitErrorMessage = e.getMessage();
        }
    }

    @Override
    public void start(Stage primaryStage) {
        Thread.currentThread().setUncaughtExceptionHandler((thread, throwable) -> {
            LOGGER.log(Level.SEVERE, "Uncaught exception on JavaFX Application Thread", throwable);
            if (errorReporter != null) {
                errorReporter.report(throwable);
            }
        });

        if (databaseInitErrorMessage != null) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(AppConfig.APP_NAME);
            alert.setHeaderText(null);
            alert.setContentText(String.format(com.prepai.util.Messages.STARTUP_DB_ERROR, databaseFolder));
            alert.showAndWait();
            Platform.exit();
            return;
        }

        Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
        WindowSizing.Dimensions initialSize = WindowSizing.calculateInitialSize(visualBounds.getWidth(), visualBounds.getHeight());
        WindowSizing.Dimensions minSize = WindowSizing.calculateMinimumSize(visualBounds.getWidth(), visualBounds.getHeight());
        WindowSizing.WindowBounds centered = WindowSizing.calculateCenteredPosition(
                visualBounds.getMinX(), visualBounds.getMinY(),
                visualBounds.getWidth(), visualBounds.getHeight(),
                initialSize.width(), initialSize.height()
        );

        primaryStage.setTitle(AppConfig.APP_NAME);
        primaryStage.setMinWidth(minSize.width());
        primaryStage.setMinHeight(minSize.height());
        primaryStage.setWidth(initialSize.width());
        primaryStage.setHeight(initialSize.height());
        primaryStage.setX(centered.x());
        primaryStage.setY(centered.y());

        int[] iconSizes = {16, 32, 48, 64, 128, 256};
        for (int size : iconSizes) {
            InputStream is = getClass().getResourceAsStream("/icons/icon-" + size + ".png");
            if (is != null) {
                primaryStage.getIcons().add(new Image(is));
            }
        }

        StackPane root = new StackPane();
        Scene scene = new Scene(root, initialSize.width(), initialSize.height());

        ThemeManager.applyTheme(scene, Theme.LIGHT);

        navigator = new ScreenNavigator(scene);
        navigator.showFullScreen(ScreenNavigator.Screen.SIGN_IN);

        primaryStage.setScene(scene);
        primaryStage.setOnCloseRequest(e -> Platform.exit());
        primaryStage.show();
    }

    @Override
    public void stop() {
        AppContext.getInstance().shutdown();
        LoggingConfig.closeFileLogging();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
