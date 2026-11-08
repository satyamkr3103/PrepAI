package com.prepai;

import com.prepai.config.AppContext;
import com.prepai.controller.BaseController;
import com.prepai.database.DatabaseManager;
import com.prepai.util.ScreenNavigator;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

public class FxmlLoadTest {

    @BeforeAll
    static void initFx() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException ignored) {
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "/fxml/analytics/analytics.fxml",
            "/fxml/attempts/past-attempts.fxml",
            "/fxml/auth/create-account.fxml",
            "/fxml/auth/sign-in.fxml",
            "/fxml/dashboard/dashboard.fxml",
            "/fxml/mock/mock-interview.fxml",
            "/fxml/practice/practice-setup.fxml",
            "/fxml/quiz/active-quiz.fxml",
            "/fxml/quiz/answer-review.fxml",
            "/fxml/quiz/quiz-results.fxml",
            "/fxml/settings/settings.fxml",
            "/fxml/shell/app-shell.fxml"
    })
    void testLoadEveryFxmlWithRealControllerFactory(String fxmlPath, @TempDir Path tempDir) throws Exception {
        Path dbPath = tempDir.resolve("fxml_test.db");
        DatabaseManager dbManager = new DatabaseManager(dbPath.toString());
        dbManager.initialize();
        AppContext appContext = new AppContext(dbManager);

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> errorRef = new AtomicReference<>();
        AtomicReference<Object> controllerRef = new AtomicReference<>();
        AtomicReference<Parent> rootRef = new AtomicReference<>();

        Platform.runLater(() -> {
            try {
                ScreenNavigator navigator = new ScreenNavigator(new Scene(new StackPane()), appContext);
                URL resource = getClass().getResource(fxmlPath);
                assertNotNull(resource, "FXML file not found: " + fxmlPath);

                FXMLLoader loader = new FXMLLoader(resource);
                loader.setControllerFactory(type -> {
                    try {
                        Object controller = type.getDeclaredConstructor().newInstance();
                        if (controller instanceof BaseController base) {
                            base.setNavigator(navigator);
                            base.setAppContext(appContext);
                        }
                        return controller;
                    } catch (Exception e) {
                        throw new RuntimeException("Failed creating controller: " + type.getName(), e);
                    }
                });

                Parent root = loader.load();
                rootRef.set(root);
                controllerRef.set(loader.getController());
            } catch (Throwable t) {
                errorRef.set(t);
            } finally {
                latch.countDown();
            }
        });

        boolean completed = latch.await(10, TimeUnit.SECONDS);
        assertTrue(completed, "FXML load timed out for " + fxmlPath);
        if (errorRef.get() != null) {
            fail("Failed loading FXML " + fxmlPath + ": " + errorRef.get().getMessage(), errorRef.get());
        }

        assertNotNull(rootRef.get(), "Root must not be null for " + fxmlPath);
        Object controller = controllerRef.get();
        assertNotNull(controller, "Controller must not be null for " + fxmlPath);

        URL resource = getClass().getResource(fxmlPath);
        assertNotNull(resource);
        String content;
        try (InputStream is = resource.openStream()) {
            content = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }

        Set<String> declaredFxIds = new HashSet<>();
        Matcher fxIdMatcher = Pattern.compile("fx:id=\"([^\"]+)\"").matcher(content);
        while (fxIdMatcher.find()) {
            declaredFxIds.add(fxIdMatcher.group(1));
        }

        Class<?> clazz = controller.getClass();
        while (clazz != null && clazz != Object.class) {
            for (Field field : clazz.getDeclaredFields()) {
                if (field.isAnnotationPresent(FXML.class)) {
                    if (declaredFxIds.contains(field.getName())) {
                        field.setAccessible(true);
                        Object val = field.get(controller);
                        assertNotNull(val, "Field @" + field.getName() + " in " + clazz.getSimpleName() + " for FXML " + fxmlPath + " was not injected");
                    }
                }
            }
            clazz = clazz.getSuperclass();
        }
    }
}
