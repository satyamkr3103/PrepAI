package com.prepai.util;

import javafx.scene.text.Font;

import java.io.InputStream;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class FontLoader {

    private static final Logger LOGGER = Logger.getLogger(FontLoader.class.getName());

    private static final String FONTS_DIR = "/fonts/";

    private static final String[] FONT_FILES = {
            "Newsreader-Regular.ttf",
            "Newsreader-Medium.ttf",
            "Newsreader-SemiBold.ttf",
            "Newsreader-Italic.ttf",
            "Geist-Regular.ttf",
            "Geist-Medium.ttf",
            "Geist-SemiBold.ttf",
            "JetBrainsMono-Regular.ttf",
            "JetBrainsMono-Medium.ttf"
    };

    private static final Map<String, FontInfo> REGISTERED_FONTS = new LinkedHashMap<>();

    public record FontInfo(String filename, String fontName, String fontFamily) {
    }

    private FontLoader() {
    }

    public static void loadFonts() {
        for (String file : FONT_FILES) {
            String path = FONTS_DIR + file;
            try (InputStream is = FontLoader.class.getResourceAsStream(path)) {
                if (is == null) {
                    LOGGER.log(Level.WARNING, "Font file not found on classpath: {0}", path);
                    continue;
                }
                Font loadedFont = Font.loadFont(is, 14.0);
                if (loadedFont != null) {
                    FontInfo info = new FontInfo(file, loadedFont.getName(), loadedFont.getFamily());
                    REGISTERED_FONTS.put(file, info);
                    LOGGER.log(Level.INFO, "Loaded font: {0} -> Name: \"{1}\", Family: \"{2}\"",
                            new Object[] { file, loadedFont.getName(), loadedFont.getFamily() });
                } else {
                    LOGGER.log(Level.WARNING, "Failed to load font from resource: {0}", path);
                }
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Exception loading font file: " + path, e);
            }
        }
    }

    public static Map<String, FontInfo> getRegisteredFonts() {
        return Collections.unmodifiableMap(REGISTERED_FONTS);
    }
}
