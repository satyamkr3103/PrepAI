package com.prepai.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class GroqConfigTest {

    @Test
    public void testNotConfiguredWhenEmptyOrPlaceholder() {
        GroqConfig nullConfig = new GroqConfig(null, null, 0);
        assertFalse(nullConfig.isConfigured());
        assertNull(nullConfig.getApiKey());
        assertEquals("", nullConfig.getMaskedApiKey());
        assertEquals(GroqConfig.DEFAULT_MODEL, nullConfig.getModel());
        assertEquals(GroqConfig.DEFAULT_TIMEOUT_SECONDS, nullConfig.getTimeoutSeconds());

        GroqConfig blankConfig = new GroqConfig("   ", null, -5);
        assertFalse(blankConfig.isConfigured());
        assertNull(blankConfig.getApiKey());

        GroqConfig placeholderConfig = new GroqConfig(GroqConfig.PLACEHOLDER_KEY, "model-x", 30);
        assertFalse(placeholderConfig.isConfigured());
        assertNull(placeholderConfig.getApiKey());
        assertEquals("model-x", placeholderConfig.getModel());
        assertEquals(30, placeholderConfig.getTimeoutSeconds());
    }

    @Test
    public void testMaskedApiKeyAndToStringNeverExposesKey() {
        String secret = "test-sample-key-1234567890-abcdefghij";
        GroqConfig config = new GroqConfig(secret, "llama-test", 60);
        assertTrue(config.isConfigured());
        assertEquals(secret, config.getApiKey());

        String masked = config.getMaskedApiKey();
        assertTrue(masked.startsWith("test"));
        assertTrue(masked.endsWith("ghij"));
        assertTrue(masked.contains("..."));
        assertFalse(masked.contains("1234567890"));

        String str = config.toString();
        assertFalse(str.contains(secret));
        assertTrue(str.contains(masked));
    }

    @Test
    public void testShortKeyMasking() {
        GroqConfig config = new GroqConfig("short", null, 45);
        assertEquals("********", config.getMaskedApiKey());
    }

    @Test
    public void testResolutionOrderEnvTakesPrecedenceOverFiles(@TempDir Path tempDir) throws IOException {
        Path workingFile = tempDir.resolve("working.properties");
        Path homeFile = tempDir.resolve("home.properties");

        Files.writeString(workingFile, "groq.api.key=key-working\ngroq.model=model-working\ngroq.timeout.seconds=25\n");
        Files.writeString(homeFile, "groq.api.key=key-home\ngroq.model=model-home\ngroq.timeout.seconds=15\n");

        Map<String, String> env = Map.of("GROQ_API_KEY", "key-env");
        GroqConfig config = GroqConfig.load(env, workingFile, homeFile);

        assertEquals("key-env", config.getApiKey());
        assertEquals("model-working", config.getModel());
        assertEquals(25, config.getTimeoutSeconds());
    }

    @Test
    public void testResolutionOrderWorkingDirTakesPrecedenceOverHome(@TempDir Path tempDir) throws IOException {
        Path workingFile = tempDir.resolve("working.properties");
        Path homeFile = tempDir.resolve("home.properties");

        Files.writeString(workingFile, "groq.api.key=key-working\ngroq.model=model-working\ngroq.timeout.seconds=20\n");
        Files.writeString(homeFile, "groq.api.key=key-home\ngroq.model=model-home\ngroq.timeout.seconds=10\n");

        GroqConfig config = GroqConfig.load(Map.of(), workingFile, homeFile);

        assertEquals("key-working", config.getApiKey());
        assertEquals("model-working", config.getModel());
        assertEquals(20, config.getTimeoutSeconds());
    }

    @Test
    public void testResolutionOrderHomeFallbackWhenWorkingDirMissing(@TempDir Path tempDir) throws IOException {
        Path nonExistent = tempDir.resolve("non-existent.properties");
        Path homeFile = tempDir.resolve("home.properties");

        Files.writeString(homeFile, "groq.api.key=key-home\ngroq.model=model-home\ngroq.timeout.seconds=35\n");

        GroqConfig config = GroqConfig.load(Map.of(), nonExistent, homeFile);

        assertEquals("key-home", config.getApiKey());
        assertEquals("model-home", config.getModel());
        assertEquals(35, config.getTimeoutSeconds());
    }

    @Test
    public void testResolutionOrderDefaultsWhenNoSourcesPresent(@TempDir Path tempDir) {
        Path nonExistent1 = tempDir.resolve("none1.properties");
        Path nonExistent2 = tempDir.resolve("none2.properties");

        GroqConfig config = GroqConfig.load(Map.of(), nonExistent1, nonExistent2);

        assertFalse(config.isConfigured());
        assertEquals(GroqConfig.DEFAULT_MODEL, config.getModel());
        assertEquals(GroqConfig.DEFAULT_TIMEOUT_SECONDS, config.getTimeoutSeconds());
    }
}
