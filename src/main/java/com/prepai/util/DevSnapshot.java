package com.prepai.util;

import com.prepai.config.AppContext;
import com.prepai.controller.BaseController;
import com.prepai.controller.analytics.ProgressAnalyticsController;
import com.prepai.controller.attempts.PastAttemptsController;
import com.prepai.controller.dashboard.DashboardController;
import com.prepai.controller.mock.MockInterviewController;
import com.prepai.controller.practice.PracticeSetupController;
import com.prepai.controller.quiz.ActiveQuizController;
import com.prepai.controller.quiz.QuizResultsController;
import com.prepai.controller.review.AnswerReviewController;
import com.prepai.controller.settings.SettingsController;
import com.prepai.controller.shell.AppShellController;
import com.prepai.database.DatabaseManager;
import com.prepai.database.DemoDataSeeder;
import com.prepai.model.AnswerOption;
import com.prepai.model.AttemptAnswer;
import com.prepai.model.AttemptSort;
import com.prepai.model.AttemptSummary;
import com.prepai.model.Difficulty;
import com.prepai.model.HistoryQuery;
import com.prepai.model.QuizAttempt;
import com.prepai.model.QuizSession;
import com.prepai.model.QuizSetup;
import com.prepai.model.ReviewFilter;
import com.prepai.model.SortDirection;
import com.prepai.model.Theme;
import com.prepai.model.User;
import com.prepai.service.QuizService;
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
import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
            AppContext.setInstance(context);
            DemoDataSeeder.seed(context);
            User demoUser = context.getUserDao().findByEmail(DemoDataSeeder.DEMO_EMAIL).orElseThrow();
            User cleanUser = context.getAuthService().register("New Student", "new@example.com", "Demo1234", "Demo1234");
            User firstUser = context.getAuthService().register("Single Attempt", "single@example.com", "Demo1234", "Demo1234");
            User heavyUser = context.getAuthService().register("Heavy User", "heavy@example.com", "Demo1234", "Demo1234");
            User fixtureUser = context.getAuthService().register("Fixture Review", "fixture@example.com", "Demo1234", "Demo1234");
            Instant heavyBase = Instant.parse("2026-06-01T10:00:00Z");
            for (int i = 1; i <= 120; i++) {
                String ts = heavyBase.plus(i * 12, ChronoUnit.HOURS).toString();
                QuizAttempt att = new QuizAttempt(
                        0, heavyUser.getId(), Difficulty.MEDIUM, 10, 750, 400,
                        (i % 10), 10 - (i % 10), 0, (i % 10) * 10.0, false, ts
                );
                context.getQuizAttemptDao().saveAttempt(att, Set.of((i % 8) + 1), List.of());
            }

            List<AttemptSummary> demoAttempts = context.getQuizAttemptDao().findPage(demoUser.getId(), null, null, AttemptSort.DATE, SortDirection.DESC, 1, 1);
            int typicalAttemptId = demoAttempts.get(0).id();

            QuizAttempt firstAtt = new QuizAttempt(
                    0, firstUser.getId(), Difficulty.MEDIUM, 10, 600, 420,
                    8, 2, 0, 80.0, false, "2026-11-08T01:00:00Z"
            );
            List<AttemptAnswer> firstAns = new ArrayList<>();
            for (int i = 1; i <= 10; i++) {
                firstAns.add(new AttemptAnswer(0, 0, i, i, (i <= 8 ? AnswerOption.A : AnswerOption.B), (i <= 8)));
            }
            int firstAttemptId = context.getQuizAttemptDao().saveAttempt(firstAtt, Set.of(1), firstAns);

            QuizAttempt notAnsAtt = new QuizAttempt(
                    0, fixtureUser.getId(), Difficulty.MEDIUM, 10, 600, 480,
                    6, 2, 2, 60.0, false, "2026-11-08T02:00:00Z"
            );
            List<AttemptAnswer> notAnsList = new ArrayList<>();
            for (int i = 1; i <= 10; i++) {
                AnswerOption sel = (i <= 6) ? AnswerOption.A : (i <= 8 ? AnswerOption.B : null);
                boolean corr = (i <= 6);
                notAnsList.add(new AttemptAnswer(0, 0, i, i, sel, corr));
            }
            int notAnsAttemptId = context.getQuizAttemptDao().saveAttempt(notAnsAtt, Set.of(1, 2), notAnsList);

            QuizAttempt autoAtt = new QuizAttempt(
                    0, fixtureUser.getId(), Difficulty.HARD, 10, 600, 600,
                    5, 3, 2, 50.0, true, "2026-11-08T02:15:00Z"
            );
            List<AttemptAnswer> autoAnsList = new ArrayList<>();
            for (int i = 1; i <= 10; i++) {
                AnswerOption sel = (i <= 5) ? AnswerOption.A : (i <= 8 ? AnswerOption.C : null);
                boolean corr = (i <= 5);
                autoAnsList.add(new AttemptAnswer(0, 0, i, i, sel, corr));
            }
            int autoAttemptId = context.getQuizAttemptDao().saveAttempt(autoAtt, Set.of(3), autoAnsList);

            QuizAttempt codeAtt = new QuizAttempt(
                    0, fixtureUser.getId(), Difficulty.MEDIUM, 5, 300, 180,
                    4, 1, 0, 80.0, false, "2026-11-08T02:30:00Z"
            );
            List<AttemptAnswer> codeAnsList = List.of(
                    new AttemptAnswer(0, 0, 11, 1, AnswerOption.B, true),
                    new AttemptAnswer(0, 0, 15, 2, AnswerOption.A, true),
                    new AttemptAnswer(0, 0, 21, 3, AnswerOption.C, true),
                    new AttemptAnswer(0, 0, 25, 4, AnswerOption.B, false),
                    new AttemptAnswer(0, 0, 29, 5, AnswerOption.B, true)
            );
            int codeAttemptId = context.getQuizAttemptDao().saveAttempt(codeAtt, Set.of(1), codeAnsList);

            int[][] dimensions = {
                    {1440, 900},
                    {1280, 800}
            };

            Theme[] themes = {
                    Theme.LIGHT,
                    Theme.DARK
            };

            String[] authScreens = {
                    "sign-in",
                    "create-account"
            };

            for (String screenName : authScreens) {
                String fxmlPath = "/fxml/auth/" + screenName + ".fxml";
                for (Theme theme : themes) {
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
                for (Theme theme : themes) {
                    for (int[] dim : dimensions) {
                        int width = dim[0];
                        int height = dim[1];
                        captureDashboardScreen(stage, context, target.prefix(), target.user(), theme, width, height, outputDir);
                    }
                }
            }

            for (Theme theme : themes) {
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
                for (Theme theme : themes) {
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
                for (Theme theme : themes) {
                    captureQuizDialog(stage, context, demoUser, dialog, theme, 1440, 900, outputDir);
                }
            }

            for (Theme theme : themes) {
                captureResultsScreen(stage, context, "results-typical", demoUser, typicalAttemptId, theme, 1440, 900, outputDir);
                captureResultsScreen(stage, context, "results-typical", demoUser, typicalAttemptId, theme, 1280, 800, outputDir);
                captureResultsScreen(stage, context, "results-firstattempt", firstUser, firstAttemptId, theme, 1440, 900, outputDir);
                captureResultsScreen(stage, context, "results-notanswered", fixtureUser, notAnsAttemptId, theme, 1440, 900, outputDir);
                captureResultsScreen(stage, context, "results-autosubmitted", fixtureUser, autoAttemptId, theme, 1440, 900, outputDir);

                captureReviewScreen(stage, context, "review-correct", fixtureUser, notAnsAttemptId, 1, ReviewFilter.ALL, theme, 1440, 900, outputDir);
                captureReviewScreen(stage, context, "review-wrong", fixtureUser, notAnsAttemptId, 7, ReviewFilter.ALL, theme, 1440, 900, outputDir);
                captureReviewScreen(stage, context, "review-wrong", fixtureUser, notAnsAttemptId, 7, ReviewFilter.ALL, theme, 1280, 800, outputDir);
                captureReviewScreen(stage, context, "review-notanswered", fixtureUser, notAnsAttemptId, 9, ReviewFilter.ALL, theme, 1440, 900, outputDir);
                captureReviewScreen(stage, context, "review-filtered-incorrect", fixtureUser, notAnsAttemptId, 7, ReviewFilter.INCORRECT, theme, 1440, 900, outputDir);
                captureReviewScreen(stage, context, "review-codequestion", fixtureUser, codeAttemptId, 1, ReviewFilter.ALL, theme, 1440, 900, outputDir);

                capturePastAttemptsScreen(stage, context, "past-attempts-page1", demoUser,
                        new HistoryQuery(null, null, AttemptSort.DATE, SortDirection.DESC, 1, 12), theme, 1440, 900, outputDir);
                capturePastAttemptsScreen(stage, context, "past-attempts-page1", demoUser,
                        new HistoryQuery(null, null, AttemptSort.DATE, SortDirection.DESC, 1, 12), theme, 1280, 800, outputDir);
                capturePastAttemptsScreen(stage, context, "past-attempts-page2", demoUser,
                        new HistoryQuery(null, null, AttemptSort.DATE, SortDirection.DESC, 2, 12), theme, 1440, 900, outputDir);
                capturePastAttemptsScreen(stage, context, "past-attempts-emptyfilter", demoUser,
                        new HistoryQuery(8, Difficulty.EASY, AttemptSort.DATE, SortDirection.DESC, 1, 12), theme, 1440, 900, outputDir);
                capturePastAttemptsScreen(stage, context, "past-attempts-newuser", cleanUser,
                        new HistoryQuery(null, null, AttemptSort.DATE, SortDirection.DESC, 1, 12), theme, 1440, 900, outputDir);

                captureAnalyticsScreen(stage, context, "analytics-typical-last30", demoUser, ScoreRange.LAST_30, theme, 1440, 900, outputDir);
                captureAnalyticsScreen(stage, context, "analytics-typical-last10", demoUser, ScoreRange.LAST_10, theme, 1440, 900, outputDir);
                captureAnalyticsScreen(stage, context, "analytics-typical-all", demoUser, ScoreRange.ALL, theme, 1440, 900, outputDir);
                captureAnalyticsScreen(stage, context, "analytics-newuser", cleanUser, ScoreRange.LAST_30, theme, 1440, 900, outputDir);
                captureAnalyticsScreen(stage, context, "analytics-oneattempt", firstUser, ScoreRange.LAST_30, theme, 1440, 900, outputDir);
                captureAnalyticsScreen(stage, context, "analytics-heavy120-all", heavyUser, ScoreRange.ALL, theme, 1440, 900, outputDir);
                captureAnalyticsScreen(stage, context, "analytics-typical", demoUser, ScoreRange.LAST_30, theme, 1280, 800, outputDir);

                for (int[] dim : dimensions) {
                    captureSettingsScreen(stage, context, "settings-lightselected", demoUser, Theme.LIGHT, false, theme, dim[0], dim[1], outputDir);
                    captureSettingsScreen(stage, context, "settings-darkselected", demoUser, Theme.DARK, false, theme, dim[0], dim[1], outputDir);
                    captureMockInterviewScreen(stage, context, "mock-interview", demoUser, theme, dim[0], dim[1], outputDir);
                }
                captureSettingsScreen(stage, context, "settings-saveerror", demoUser, Theme.DARK, true, theme, 1440, 900, outputDir);
            }

            runLiveToggleParityCheck(stage, context, demoUser, fixtureUser, typicalAttemptId, notAnsAttemptId);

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
                                          String screenName, Theme theme,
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

            String themeStr = theme == Theme.LIGHT ? "light" : "dark";
            String filename = String.format("%s-%s-%dx%d.png", screenName, themeStr, width, height);
            File outputFile = new File(outputDir, filename);
            ImageIO.write(bImage, "png", outputFile);

            LOGGER.info("Captured snapshot: " + filename);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error capturing snapshot for " + screenName, e);
        }
    }

    private static void captureDashboardScreen(Stage stage, AppContext context,
                                               String prefix, User user, Theme theme,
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

            String themeStr = theme == Theme.LIGHT ? "light" : "dark";
            String filename = String.format("%s-%s-%dx%d.png", prefix, themeStr, width, height);
            File outputFile = new File(outputDir, filename);
            ImageIO.write(bImage, "png", outputFile);

            LOGGER.info("Captured snapshot: " + filename);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error capturing dashboard snapshot for " + prefix, e);
        }
    }

    private static void capturePracticeScreen(Stage stage, AppContext context, User user,
                                              boolean preselected, Theme theme,
                                              int width, int height, File outputDir) {
        try {
            context.getSessionManager().setCurrentUser(user);

            if (preselected) {
                QuizSetup setup = new QuizSetup(Set.of(1, 2, 4), Difficulty.HARD, 20);
                context.getNavigationState().setPendingQuizSetup(setup);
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

            String themeStr = theme == Theme.LIGHT ? "light" : "dark";
            String prefix = preselected ? "practice-preselected" : "practice-default";
            String filename = String.format("%s-%s-%dx%d.png", prefix, themeStr, width, height);
            File outputFile = new File(outputDir, filename);
            ImageIO.write(bImage, "png", outputFile);

            LOGGER.info("Captured snapshot: " + filename);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error capturing practice snapshot", e);
        }
    }

    private static void captureActiveQuizScreen(Stage stage, AppContext context, User user,
                                                String variant, Theme theme,
                                                int width, int height, File outputDir) {
        try {
            context.getSessionManager().setCurrentUser(user);

            QuizSetup setup = new QuizSetup(Set.of(1, 2), Difficulty.MEDIUM, 20);
            QuizService.PreparedQuiz prepared = context.getQuizService().prepare(setup);
            QuizSession session = prepared.session();

            FXMLLoader loader = new FXMLLoader(DevSnapshot.class.getResource("/fxml/quiz/active-quiz.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, width, height);
            ScreenNavigator navigator = new ScreenNavigator(scene, context);

            ActiveQuizController controller = loader.getController();
            controller.setNavigator(navigator);
            controller.setAppContext(context);
            controller.initQuizSession(session);

            if ("midquiz".equals(variant)) {
                controller.setSnapshotState(1119);
            } else if ("codesnippet".equals(variant)) {
                controller.setSnapshotState(765);
            } else if ("timer-warning".equals(variant)) {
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

            String themeStr = theme == Theme.LIGHT ? "light" : "dark";
            String filename = String.format("active-quiz-%s-%s-%dx%d.png", variant, themeStr, width, height);
            File outputFile = new File(outputDir, filename);
            ImageIO.write(bImage, "png", outputFile);

            LOGGER.info("Captured snapshot: " + filename);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error capturing active quiz snapshot: " + variant, e);
        }
    }

    private static void captureQuizDialog(Stage stage, AppContext context, User user,
                                          String dialogType, Theme theme,
                                          int width, int height, File outputDir) {
        try {
            context.getSessionManager().setCurrentUser(user);

            QuizSetup setup = new QuizSetup(Set.of(1, 2), Difficulty.MEDIUM, 20);
            QuizService.PreparedQuiz prepared = context.getQuizService().prepare(setup);
            QuizSession session = prepared.session();

            FXMLLoader loader = new FXMLLoader(DevSnapshot.class.getResource("/fxml/quiz/active-quiz.fxml"));
            Parent root = loader.load();

            Scene scene = new Scene(root, width, height);
            ScreenNavigator navigator = new ScreenNavigator(scene, context);

            ActiveQuizController controller = loader.getController();
            controller.setNavigator(navigator);
            controller.setAppContext(context);
            controller.initQuizSession(session);
            controller.setSnapshotState(1119);

            if ("submit-dialog".equals(dialogType)) {
                controller.showSubmitDialogForSnapshot();
            } else if ("times-up-calculating".equals(dialogType)) {
                controller.showTimesUpCalculatingForSnapshot();
            } else if ("times-up-finished".equals(dialogType)) {
                controller.showTimesUpFinishedForSnapshot();
            } else if ("exit-confirmation".equals(dialogType)) {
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

            String themeStr = theme == Theme.LIGHT ? "light" : "dark";
            String filename = String.format("quiz-%s-%s-%dx%d.png", dialogType, themeStr, width, height);
            File outputFile = new File(outputDir, filename);
            ImageIO.write(bImage, "png", outputFile);

            LOGGER.info("Captured snapshot: " + filename);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error capturing quiz dialog snapshot: " + dialogType, e);
        }
    }

    private static void captureResultsScreen(Stage stage, AppContext context,
                                             String scenario, User user, int attemptId,
                                             Theme theme, int width, int height,
                                             File outputDir) {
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

            shell.showResults(attemptId);
            QuizResultsController resultsController = shell.getCurrentResultsController();
            if (resultsController != null) {
                resultsController.loadResultDataSync(user.getId(), attemptId);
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

            String themeStr = theme == Theme.LIGHT ? "light" : "dark";
            String filename = String.format("%s-%s-%dx%d.png", scenario, themeStr, width, height);
            File outputFile = new File(outputDir, filename);
            ImageIO.write(bImage, "png", outputFile);

            LOGGER.info("Captured snapshot: " + filename);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error capturing results snapshot: " + scenario, e);
        }
    }

    private static void captureReviewScreen(Stage stage, AppContext context,
                                            String scenario, User user, int attemptId,
                                            int position, ReviewFilter filter,
                                            Theme theme, int width, int height,
                                            File outputDir) {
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

            shell.showReview(attemptId, position, filter);
            AnswerReviewController reviewController = shell.getCurrentReviewController();
            if (reviewController != null) {
                reviewController.loadReviewDataSync(user.getId(), attemptId, position, filter);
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

            String themeStr = theme == Theme.LIGHT ? "light" : "dark";
            String filename = String.format("%s-%s-%dx%d.png", scenario, themeStr, width, height);
            File outputFile = new File(outputDir, filename);
            ImageIO.write(bImage, "png", outputFile);

            LOGGER.info("Captured snapshot: " + filename);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error capturing review snapshot: " + scenario, e);
        }
    }

    private static void capturePastAttemptsScreen(Stage stage, AppContext context,
                                                  String scenario, User user, HistoryQuery query,
                                                  Theme theme, int width, int height,
                                                  File outputDir) {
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

            shell.showPastAttempts();
            PastAttemptsController pastController = shell.getCurrentPastAttemptsController();
            if (pastController != null) {
                pastController.loadHistoryDataSync(user.getId(), query);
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

            String themeStr = theme == Theme.LIGHT ? "light" : "dark";
            String filename = String.format("%s-%s-%dx%d.png", scenario, themeStr, width, height);
            File outputFile = new File(outputDir, filename);
            ImageIO.write(bImage, "png", outputFile);

            LOGGER.info("Captured snapshot: " + filename);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error capturing past attempts snapshot: " + scenario, e);
        }
    }

    private static void captureAnalyticsScreen(Stage stage, AppContext context,
                                               String scenario, User user, ScoreRange range,
                                               Theme theme, int width, int height,
                                               File outputDir) {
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

            shell.showAnalytics();
            ProgressAnalyticsController analyticsController = shell.getCurrentAnalyticsController();
            if (analyticsController != null) {
                analyticsController.loadAnalyticsSync(user.getId());
                if (range == ScoreRange.LAST_10) {
                    analyticsController.onLast10Click();
                } else if (range == ScoreRange.LAST_30) {
                    analyticsController.onLast30Click();
                } else if (range == ScoreRange.ALL) {
                    analyticsController.onAllClick();
                }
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

            String themeStr = theme == Theme.LIGHT ? "light" : "dark";
            String filename = String.format("%s-%s-%dx%d.png", scenario, themeStr, width, height);
            File outputFile = new File(outputDir, filename);
            ImageIO.write(bImage, "png", outputFile);

            LOGGER.info("Captured snapshot: " + filename);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error capturing analytics snapshot: " + scenario, e);
        }
    }

    private static void captureSettingsScreen(Stage stage, AppContext context,
                                              String scenario, User user, Theme selectedTheme,
                                              boolean showSaveError,
                                              Theme theme, int width, int height,
                                              File outputDir) {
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

            shell.showSettings();
            SettingsController settingsController = shell.getCurrentSettingsController();
            if (settingsController != null) {
                settingsController.loadSync(user.getId());
                if (selectedTheme == Theme.DARK) {
                    settingsController.onDarkCardClick();
                } else {
                    settingsController.onLightCardClick();
                }
                if (showSaveError) {
                    settingsController.showSaveErrorForSnapshot();
                }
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

            String themeStr = theme == Theme.LIGHT ? "light" : "dark";
            String filename = String.format("%s-%s-%dx%d.png", scenario, themeStr, width, height);
            File outputFile = new File(outputDir, filename);
            ImageIO.write(bImage, "png", outputFile);

            LOGGER.info("Captured snapshot: " + filename);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error capturing settings snapshot: " + scenario, e);
        }
    }

    private static void captureMockInterviewScreen(Stage stage, AppContext context,
                                                   String scenario, User user,
                                                   Theme theme, int width, int height,
                                                   File outputDir) {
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

            shell.showMockInterview();

            ThemeManager.applyTheme(scene, theme);

            stage.setScene(scene);
            stage.setWidth(width);
            stage.setHeight(height);
            stage.show();

            root.applyCss();
            root.layout();

            WritableImage fxImage = root.snapshot(new SnapshotParameters(), null);
            BufferedImage bImage = toBufferedImage(fxImage);

            String themeStr = theme == Theme.LIGHT ? "light" : "dark";
            String filename = String.format("%s-%s-%dx%d.png", scenario, themeStr, width, height);
            File outputFile = new File(outputDir, filename);
            ImageIO.write(bImage, "png", outputFile);

            LOGGER.info("Captured snapshot: " + filename);
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error capturing mock interview snapshot: " + scenario, e);
        }
    }

    private static void runLiveToggleParityCheck(Stage stage, AppContext context,
                                                User demoUser, User fixtureUser,
                                                int typicalAttemptId, int notAnsAttemptId) {
        LOGGER.info("Starting Live-Toggle Parity Check on 8 screens plus controls...");
        File parityDir = new File("build-snapshots/parity");
        parityDir.mkdirs();

        String[] screens = {
                "Dashboard",
                "Practice",
                "Analytics",
                "Past Attempts",
                "Review",
                "Results",
                "Settings",
                "Mock Interview"
        };

        for (String screenName : screens) {
            try {
                BufferedImage darkFresh = renderScreenForParity(stage, context, demoUser, fixtureUser, typicalAttemptId, notAnsAttemptId, screenName, 0);
                BufferedImage darkToggled = renderScreenForParity(stage, context, demoUser, fixtureUser, typicalAttemptId, notAnsAttemptId, screenName, 1);

                String slug = screenName.toLowerCase().replace(" ", "-");
                ImageIO.write(darkFresh, "png", new File(parityDir, slug + "-fresh-dark.png"));
                ImageIO.write(darkToggled, "png", new File(parityDir, slug + "-toggled-dark.png"));

                int diffCount = 0;
                int w = darkFresh.getWidth();
                int h = darkFresh.getHeight();
                for (int y = 0; y < h; y++) {
                    for (int x = 0; x < w; x++) {
                        if (darkFresh.getRGB(x, y) != darkToggled.getRGB(x, y)) {
                            diffCount++;
                        }
                    }
                }
                LOGGER.info(String.format("PARITY_CHECK: %-15s -> dimensions %dx%d, differing pixels: %d / %d (%.2f%%)",
                        screenName, w, h, diffCount, (w * h), (diffCount * 100.0) / (w * h)));
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error in parity check for " + screenName, e);
            }
        }

        try {
            BufferedImage darkFresh = renderScreenForParity(stage, context, demoUser, fixtureUser, typicalAttemptId, notAnsAttemptId, "Dashboard", 0);
            BufferedImage lightFresh = renderScreenForParity(stage, context, demoUser, fixtureUser, typicalAttemptId, notAnsAttemptId, "Dashboard", 2);
            BufferedImage darkTokenChanged = renderScreenForParity(stage, context, demoUser, fixtureUser, typicalAttemptId, notAnsAttemptId, "Dashboard", 3);

            ImageIO.write(darkFresh, "png", new File(parityDir, "control-dashboard-fresh-dark.png"));
            ImageIO.write(lightFresh, "png", new File(parityDir, "control-dashboard-fresh-light.png"));
            ImageIO.write(darkTokenChanged, "png", new File(parityDir, "control-dashboard-token-changed.png"));

            int diffLight = 0;
            int diffToken = 0;
            int diffSelf = 0;
            int w = darkFresh.getWidth();
            int h = darkFresh.getHeight();
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int darkRgb = darkFresh.getRGB(x, y);
                    if (darkRgb != lightFresh.getRGB(x, y)) {
                        diffLight++;
                    }
                    if (darkRgb != darkTokenChanged.getRGB(x, y)) {
                        diffToken++;
                    }
                    if (darkRgb != darkFresh.getRGB(x, y)) {
                        diffSelf++;
                    }
                }
            }
            int total = w * h;
            LOGGER.info(String.format("PARITY_CONTROL_1 (fresh dark vs fresh dark): %d / %d (%.2f%%)",
                    diffSelf, total, (diffSelf * 100.0) / total));
            LOGGER.info(String.format("PARITY_CONTROL_2 (fresh light vs fresh dark): %d / %d (%.2f%%)",
                    diffLight, total, (diffLight * 100.0) / total));
            LOGGER.info(String.format("PARITY_CONTROL_3 (fresh dark vs token changed): %d / %d (%.2f%%)",
                    diffToken, total, (diffToken * 100.0) / total));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error in parity controls check", e);
        }
    }

    private static BufferedImage renderScreenForParity(Stage stage, AppContext context,
                                                       User demoUser, User fixtureUser,
                                                       int typicalAttemptId, int notAnsAttemptId,
                                                       String screenName, int mode) throws Exception {
        User user = "Review".equals(screenName) ? fixtureUser : demoUser;
        context.getSessionManager().setCurrentUser(user);

        FXMLLoader loader = new FXMLLoader(DevSnapshot.class.getResource("/fxml/shell/app-shell.fxml"));
        Parent root = loader.load();

        Scene scene = new Scene(root, 1440, 900);
        ScreenNavigator navigator = new ScreenNavigator(scene, context);

        AppShellController shell = loader.getController();
        shell.setNavigator(navigator);
        shell.setAppContext(context);
        navigator.setAppShellController(shell);
        shell.onInit();

        switch (screenName) {
            case "Dashboard" -> {
                shell.showDashboard();
                DashboardController c = shell.getCurrentDashboardController();
                if (c != null) {
                    c.loadDashboardDataSync(demoUser.getId());
                }
            }
            case "Practice" -> {
                context.getNavigationState().setPendingQuizSetup(null);
                shell.showPractice();
            }
            case "Analytics" -> {
                shell.showAnalytics();
                ProgressAnalyticsController c = shell.getCurrentAnalyticsController();
                if (c != null) {
                    c.loadAnalyticsSync(demoUser.getId());
                    c.onLast30Click();
                }
            }
            case "Past Attempts" -> {
                shell.showPastAttempts();
                PastAttemptsController c = shell.getCurrentPastAttemptsController();
                if (c != null) {
                    c.loadHistoryDataSync(demoUser.getId(), new HistoryQuery(null, null, AttemptSort.DATE, SortDirection.DESC, 1, 12));
                }
            }
            case "Review" -> {
                shell.showReview(notAnsAttemptId, 1, ReviewFilter.ALL);
                AnswerReviewController c = shell.getCurrentReviewController();
                if (c != null) {
                    c.loadReviewDataSync(fixtureUser.getId(), notAnsAttemptId, 1, ReviewFilter.ALL);
                }
            }
            case "Results" -> {
                shell.showResults(typicalAttemptId);
                QuizResultsController c = shell.getCurrentResultsController();
                if (c != null) {
                    c.loadResultDataSync(demoUser.getId(), typicalAttemptId);
                }
            }
            case "Settings" -> {
                shell.showSettings();
                SettingsController c = shell.getCurrentSettingsController();
                if (c != null) {
                    c.loadSync(demoUser.getId());
                }
            }
            case "Mock Interview" -> {
                shell.showMockInterview();
            }
        }

        if (mode == 1) {
            ThemeManager.applyTheme(scene, Theme.LIGHT);
            stage.setScene(scene);
            stage.setWidth(1440);
            stage.setHeight(900);
            stage.show();
            root.applyCss();
            root.layout();

            ThemeManager.setTheme(scene, Theme.DARK);
            root.applyCss();
            root.layout();
        } else if (mode == 2) {
            ThemeManager.applyTheme(scene, Theme.LIGHT);
            stage.setScene(scene);
            stage.setWidth(1440);
            stage.setHeight(900);
            stage.show();
            root.applyCss();
            root.layout();
        } else if (mode == 3) {
            ThemeManager.applyTheme(scene, Theme.DARK);
            root.setStyle("-color-vermilion: #00FF00;");
            stage.setScene(scene);
            stage.setWidth(1440);
            stage.setHeight(900);
            stage.show();
            root.applyCss();
            root.layout();
        } else {
            ThemeManager.applyTheme(scene, Theme.DARK);
            stage.setScene(scene);
            stage.setWidth(1440);
            stage.setHeight(900);
            stage.show();
            root.applyCss();
            root.layout();
        }

        WritableImage fxImage = root.snapshot(new SnapshotParameters(), null);
        return toBufferedImage(fxImage);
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
