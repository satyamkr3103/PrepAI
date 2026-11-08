package com.prepai.util;

import com.prepai.model.Theme;
import javafx.scene.Scene;

import java.util.Objects;
import java.util.logging.Logger;

public final class ThemeManager {

    private static final Logger LOGGER = Logger.getLogger(ThemeManager.class.getName());

    private static Theme currentTheme = Theme.LIGHT;

    private static final String CSS_THEME_LIGHT = Objects.requireNonNull(
            ThemeManager.class.getResource("/css/theme-light.css")).toExternalForm();
    private static final String CSS_THEME_DARK = Objects.requireNonNull(
            ThemeManager.class.getResource("/css/theme-dark.css")).toExternalForm();
    private static final String CSS_COMPONENTS = Objects.requireNonNull(
            ThemeManager.class.getResource("/css/components.css")).toExternalForm();

    private ThemeManager() {
    }

    public static void applyTheme(Scene scene, Theme theme) {
        if (scene == null) return;

        if (!scene.getStylesheets().contains(CSS_THEME_LIGHT)) {
            scene.getStylesheets().add(CSS_THEME_LIGHT);
        }
        if (!scene.getStylesheets().contains(CSS_THEME_DARK)) {
            scene.getStylesheets().add(CSS_THEME_DARK);
        }
        if (!scene.getStylesheets().contains(CSS_COMPONENTS)) {
            scene.getStylesheets().add(CSS_COMPONENTS);
        }

        setTheme(scene, theme);
    }

    public static void setTheme(Scene scene, Theme theme) {
        if (scene == null || scene.getRoot() == null) return;
        currentTheme = (theme != null) ? theme : Theme.LIGHT;

        if (currentTheme == Theme.DARK) {
            if (!scene.getRoot().getStyleClass().contains("dark")) {
                scene.getRoot().getStyleClass().add("dark");
            }
        } else {
            scene.getRoot().getStyleClass().remove("dark");
        }
        LOGGER.info("Theme switched to: " + currentTheme);
    }

    public static void toggleTheme(Scene scene) {
        setTheme(scene, currentTheme == Theme.LIGHT ? Theme.DARK : Theme.LIGHT);
    }

    public static Theme getCurrentTheme() {
        return currentTheme;
    }
}
