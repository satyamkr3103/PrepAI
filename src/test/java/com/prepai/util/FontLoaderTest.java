package com.prepai.util;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FontLoaderTest {

    @BeforeAll
    static void initJavaFX() {
        try {
            javafx.application.Platform.startup(() -> {});
        } catch (IllegalStateException e) {
        }
    }

    @Test
    void testLoadFontsRegistersAllStaticFonts() {
        FontLoader.loadFonts();
        Map<String, FontLoader.FontInfo> fonts = FontLoader.getRegisteredFonts();

        assertFalse(fonts.isEmpty(), "Fonts map should not be empty");
        assertTrue(fonts.containsKey("Newsreader-Regular.ttf"), "Should contain Newsreader-Regular");
        assertTrue(fonts.containsKey("Newsreader-Italic.ttf"), "Should contain Newsreader-Italic");
        assertTrue(fonts.containsKey("Geist-Regular.ttf"), "Should contain Geist-Regular");
        assertTrue(fonts.containsKey("JetBrainsMono-Regular.ttf"), "Should contain JetBrainsMono-Regular");

        fonts.forEach((file, info) -> {
            assertNotNull(info.fontName(), "Font name should not be null for " + file);
            assertNotNull(info.fontFamily(), "Font family should not be null for " + file);
            System.out.println("TEST REGISTERED: " + file + " -> Name: \"" + info.fontName() + "\", Family: \"" + info.fontFamily() + "\"");
        });
    }
}
