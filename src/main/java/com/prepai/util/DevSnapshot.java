package com.prepai.util;

import com.prepai.config.AppContext;
import com.prepai.controller.BaseController;
import com.prepai.controller.dashboard.DashboardController;
import com.prepai.controller.practice.PracticeSetupController;
import com.prepai.controller.quiz.ActiveQuizController;
import com.prepai.controller.shell.AppShellController;
import com.prepai.database.DatabaseManager;
import com.prepai.database.DemoDataSeeder;
import com.prepai.model.AnswerOption;
import com.prepai.model.Difficulty;
import com.prepai.model.McqQuestion;
import com.prepai.model.QuizSession;
import com.prepai.model.QuizSetup;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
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

            for (ThemeManager.Theme theme : themes) {
                for (int[] dim : dimensions) {
                    capturePracticeScreen(stage, context, demoUser, false, theme, dim[0], dim[1], outputDir);
                    capturePracticeScreen(stage, context, demoUser, true, theme, dim[0], dim[1], outputDir);
                }
            }

            String[] activeQuizVariants = {
                    "midquiz",
                    "codesnippet",
                    "timer-warning"
            };

            for (String variant : activeQuizVariants) {
                for (ThemeManager.Theme theme : themes) {
                    for (int[] dim : dimensions) {
                        captureActiveQuizScreen(stage, context, demoUser, variant, theme, dim[0], dim[1], outputDir);
                    }
                }
            }

            String[] dialogs = {
                    "submit-dialog",
                    "times-up-calculating",
                    "times-up-finished",
                    "exit-confirmation"
            };

            for (String dialog : dialogs) {
                for (ThemeManager.Theme theme : themes) {
                    captureQuizDialog(stage, context, demoUser, dialog, theme, 1440, 900, outputDir);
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

            AppShellController shell = loader.getController();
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

    private static void capturePracticeScreen(Stage stage, AppContext context, User user,
                                              boolean shortfall, ThemeManager.Theme theme,
                                              int width, int height, File outputDir) {
        try {
            context.getSessionManager().setCurrentUser(user);
            if (shortfall) {
                context.getNavigationState().setPendingQuizSetup(
                        new QuizSetup(Set.of(1, 2), Difficulty.MEDIUM, 30)
                );
            } else {
                context.getNavigationState().setPendingQuizSetup(null);
            }

            FXMLLoader loader = new FXMLLoader(DevSnapshot.class.getResource("/fxml/shell/app-shell.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, width, height);
            ScreenNavigator navigator = new ScreenNavigator(scene, context);

            AppShellController shell = loader.getController();
            shell.setNavigator(navigator);
            shell.setAppContext(context);
            navigator.setAppShellController(shell);
            shell.onInit();

            shell.showPractice();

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
            String stateStr = shortfall ? "shortfall" : "empty";
            String filename = String.format("practice-setup-%s-%s-%dx%d.png", stateStr, themeStr, width, height);
            File outputFile = new File(outputDir, filename);
            ImageIO.write(bImage, "png", outputFile);

            LOGGER.info("Captured snapshot: " + filename);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error capturing practice snapshot", e);
        }
    }

    private static void captureActiveQuizScreen(Stage stage, AppContext context, User user,
                                                String variant, ThemeManager.Theme theme,
                                                int width, int height, File outputDir) {
        try {
            context.getSessionManager().setCurrentUser(user);
            List<McqQuestion> questions = new ArrayList<>(
                    context.getQuestionDao().findByCategoriesAndDifficulty(Set.of(3, 5), Difficulty.MEDIUM)
            );

            if (variant.equals("codesnippet") && !questions.isEmpty()) {
                McqQuestion base = questions.get(0);
                String codeText = "Consider the following method invocation:\n```java\nSystem.out.println(10 + 20 + \"PrepAI\" + 10 + 20);\n```\nWhat is the exact output printed to standard out?";
                questions.set(0, new McqQuestion(
                        base.getId(), base.getCategoryId(), base.getDifficulty(),
                        codeText, base.getOptionA(), base.getOptionB(), base.getOptionC(), base.getOptionD(),
                        base.getCorrectOption(), base.getExplanation()
                ));
            }

            QuizSetup setup = new QuizSetup(Set.of(3, 5), Difficulty.MEDIUM, questions.size());
            QuizSession session = new QuizSession(questions, setup, questions.size() * 75);

            if (variant.equals("midquiz")) {
                session.select(1, AnswerOption.A);
                session.select(2, AnswerOption.B);
                session.select(3, AnswerOption.C);
                session.select(5, AnswerOption.A);
                session.select(6, AnswerOption.D);
                session.select(7, AnswerOption.B);
                session.select(8, AnswerOption.B);
                session.goTo(7);
            } else if (variant.equals("codesnippet")) {
                session.goTo(0);
                session.select(1, AnswerOption.C);
            } else if (variant.equals("timer-warning")) {
                session.select(1, AnswerOption.A);
                session.select(2, AnswerOption.B);
                session.goTo(1);
            }

            FXMLLoader loader = new FXMLLoader(DevSnapshot.class.getResource("/fxml/quiz/active-quiz.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, width, height);
            ScreenNavigator navigator = new ScreenNavigator(scene, context);

            ActiveQuizController controller = loader.getController();
            controller.setNavigator(navigator);
            controller.setAppContext(context);
            controller.onInit();
            controller.initQuizSession(session);

            if (variant.equals("midquiz")) {
                controller.setSnapshotState(1119);
            } else if (variant.equals("codesnippet")) {
                controller.setSnapshotState(765);
            } else if (variant.equals("timer-warning")) {
                controller.setSnapshotState(105);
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
            String filename = String.format("active-quiz-%s-%s-%dx%d.png", variant, themeStr, width, height);
            File outputFile = new File(outputDir, filename);
            ImageIO.write(bImage, "png", outputFile);

            LOGGER.info("Captured snapshot: " + filename);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error capturing active quiz snapshot: " + variant, e);
        }
    }

    private static void captureQuizDialog(Stage stage, AppContext context, User user,
                                          String dialogType, ThemeManager.Theme theme,
                                          int width, int height, File outputDir) {
        try {
            context.getSessionManager().setCurrentUser(user);
            List<McqQuestion> questions = new ArrayList<>(
                    context.getQuestionDao().findByCategoriesAndDifficulty(Set.of(3, 5), Difficulty.MEDIUM)
            );

            QuizSetup setup = new QuizSetup(Set.of(3, 5), Difficulty.MEDIUM, questions.size());
            QuizSession session = new QuizSession(questions, setup, questions.size() * 75);

            for (int i = 1; i <= questions.size(); i++) {
                if (i != 4 && i != 9 && i != 15) {
                    session.select(i, AnswerOption.A);
                }
            }
            session.goTo(17);

            FXMLLoader loader = new FXMLLoader(DevSnapshot.class.getResource("/fxml/quiz/active-quiz.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, width, height);
            ScreenNavigator navigator = new ScreenNavigator(scene, context);

            ActiveQuizController controller = loader.getController();
            controller.setNavigator(navigator);
            controller.setAppContext(context);
            controller.onInit();
            controller.initQuizSession(session);
            controller.setSnapshotState(1119);

            if (dialogType.equals("submit-dialog")) {
                controller.showSubmitDialogForSnapshot();
            } else if (dialogType.equals("times-up-calculating")) {
                controller.showTimesUpCalculatingForSnapshot();
            } else if (dialogType.equals("times-up-finished")) {
                controller.showTimesUpFinishedForSnapshot();
            } else if (dialogType.equals("exit-confirmation")) {
                controller.showExitConfirmationForSnapshot();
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
            String filename = String.format("quiz-%s-%s-%dx%d.png", dialogType, themeStr, width, height);
            File outputFile = new File(outputDir, filename);
            ImageIO.write(bImage, "png", outputFile);

            LOGGER.info("Captured snapshot: " + filename);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error capturing quiz dialog snapshot: " + dialogType, e);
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
