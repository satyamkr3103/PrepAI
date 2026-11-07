package com.prepai.util;

import com.prepai.config.AppContext;
import com.prepai.controller.BaseController;
import com.prepai.database.DatabaseManager;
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
            User demoUser = context.getAuthService().register("Ananya Kumar", "demo@example.com", "Demo1234", "Demo1234");
            User cleanUser = context.getAuthService().register("New Student", "new@example.com", "Demo1234", "Demo1234");

            int[][] dimensions = {
                    {1440, 900},
                    {1280, 800}
            };

            ThemeManager.Theme[] themes = {
                    ThemeManager.Theme.LIGHT,
                    ThemeManager.Theme.DARK
            };

            String[] screens = {
                    "sign-in",
                    "create-account"
            };

            for (String screenName : screens) {
                String fxmlPath = "/fxml/auth/" + screenName + ".fxml";
                for (ThemeManager.Theme theme : themes) {
                    for (int[] dim : dimensions) {
                        int width = dim[0];
                        int height = dim[1];
                        captureAuthScreen(stage, context, fxmlPath, screenName, theme, width, height, outputDir);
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
