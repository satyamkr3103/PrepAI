package com.prepai.util;

import com.prepai.config.AppContext;
import com.prepai.controller.BaseController;
import com.prepai.controller.dashboard.DashboardController;
import com.prepai.controller.shell.AppShellController;
import com.prepai.database.DatabaseManager;
import com.prepai.database.DemoDataSeeder;
import com.prepai.model.User;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.image.PixelReader;
import javafx.scene.image.WritableImage;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class DevSnapshot {

    private static final Logger LOGGER = Logger.getLogger(DevSnapshot.class.getName());

    private record DashboardTarget(String prefix, User user) {
    }

    private DevSnapshot() {
    }

    public static void run(Stage stage) {
        LOGGER.info("Starting DevSnapshot capture session...");
        File outputDir = new File("build-snapshots");
        if (!outputDir.exists()) {
            outputDir.mkdirs();
        }

        Path tempDb = null;
        try {
            tempDb = Files.createTempFile("prepai_snapshot_", ".db");
            DatabaseManager dbManager = new DatabaseManager(tempDb.toString());
            dbManager.initialize();

            AppContext context = new AppContext(dbManager);
            DemoDataSeeder.seed(context);
            User demoUser = context.getUserDao().findByEmail(DemoDataSeeder.DEMO_EMAIL).orElseThrow();
            User cleanUser = context.getAuthService().register("New Student", "new@example.com", "Demo1234", "Demo1234");

            int[][] dimensions = {
                    {1440, 900},
                    {1280, 800}
            };

            ThemeManager.Theme[] themes = {
                    ThemeManager.Theme.LIGHT,
                    ThemeManager.Theme.DARK
            };

            String[] authScreens = {
                    "sign-in",
                    "create-account"
            };

            for (String screenName : authScreens) {
                String fxmlPath = "/fxml/auth/" + screenName + ".fxml";
                for (ThemeManager.Theme theme : themes) {
                    for (int[] dim : dimensions) {
                        int width = dim[0];
                        int height = dim[1];
                        captureAuthScreen(stage, context, fxmlPath, screenName, theme, width, height, outputDir);
                    }
                }
            }

            DashboardTarget[] dashboardTargets = {
                    new DashboardTarget("dashboard", demoUser),
                    new DashboardTarget("dashboard-newuser", cleanUser)
            };

            for (DashboardTarget target : dashboardTargets) {
                for (ThemeManager.Theme theme : themes) {
                    for (int[] dim : dimensions) {
                        int width = dim[0];
                        int height = dim[1];
                        captureDashboardScreen(stage, context, target.prefix(), target.user(), theme, width, height, outputDir);
                    }
                }
            }

            LOGGER.info("DevSnapshot completed successfully. Snapshots saved to build-snapshots/");
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed during DevSnapshot execution", e);
        } finally {
            if (tempDb != null) {
                try {
                    Files.deleteIfExists(tempDb);
                } catch (IOException ignored) {
                }
            }
            Platform.exit();
        }
    }

    private static void captureAuthScreen(Stage stage, AppContext context, String fxmlPath,
                                          String screenName, ThemeManager.Theme theme,
                                          int width, int height, File outputDir) {
        try {
            FXMLLoader loader = new FXMLLoader(DevSnapshot.class.getResource(fxmlPath));
            Parent root = loader.load();

            Object controller = loader.getController();
            Scene scene = new Scene(root, width, height);
            ScreenNavigator navigator = new ScreenNavigator(scene, context);

            if (controller instanceof BaseController baseController) {
                baseController.setNavigator(navigator);
                baseController.setAppContext(context);
                baseController.onInit();
            }

            ThemeManager.applyTheme(scene, theme);

            stage.setScene(scene);
            stage.setWidth(width);
            stage.setHeight(height);
            stage.show();

            root.applyCss();
            root.layout();

            WritableImage fxImage = root.snapshot(new SnapshotParameters(), null);
            BufferedImage bImage = toBufferedImage(fxImage);

            String themeStr = theme == ThemeManager.Theme.LIGHT ? "light" : "dark";
            String filename = String.format("%s-%s-%dx%d.png", screenName, themeStr, width, height);
            File outputFile = new File(outputDir, filename);
            ImageIO.write(bImage, "png", outputFile);

            LOGGER.info("Captured snapshot: " + filename);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error capturing snapshot for " + screenName, e);
        }
    }

    private static void captureDashboardScreen(Stage stage, AppContext context,
                                               String prefix, User user, ThemeManager.Theme theme,
                                               int width, int height, File outputDir) {
        try {
            context.getSessionManager().setCurrentUser(user);
            FXMLLoader loader = new FXMLLoader(DevSnapshot.class.getResource("/fxml/shell/app-shell.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, width, height);
            ScreenNavigator navigator = new ScreenNavigator(scene, context);

            com.prepai.controller.shell.AppShellController shell = loader.getController();
            shell.setNavigator(navigator);
            shell.setAppContext(context);
            navigator.setAppShellController(shell);
            shell.onInit();

            DashboardController dashController = shell.getCurrentDashboardController();
            if (dashController != null) {
                dashController.loadDashboardDataSync(user.getId());
            }

            ThemeManager.applyTheme(scene, theme);

            stage.setScene(scene);
            stage.setWidth(width);
            stage.setHeight(height);
            stage.show();

            root.applyCss();
            root.layout();

            WritableImage fxImage = root.snapshot(new SnapshotParameters(), null);
            BufferedImage bImage = toBufferedImage(fxImage);

            String themeStr = theme == ThemeManager.Theme.LIGHT ? "light" : "dark";
            String filename = String.format("%s-%s-%dx%d.png", prefix, themeStr, width, height);
            File outputFile = new File(outputDir, filename);
            ImageIO.write(bImage, "png", outputFile);

            LOGGER.info("Captured snapshot: " + filename);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error capturing dashboard snapshot for " + prefix, e);
        }
    }

    private static BufferedImage toBufferedImage(WritableImage fxImage) {
        int width = (int) fxImage.getWidth();
        int height = (int) fxImage.getHeight();
        BufferedImage bImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        PixelReader reader = fxImage.getPixelReader();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                bImage.setRGB(x, y, reader.getArgb(x, y));
            }
        }
        return bImage;
    }
}
