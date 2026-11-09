package com.prepai.config;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import java.util.Properties;

public final class GroqConfig {

    public static final String DEFAULT_MODEL = "llama-3.3-70b-versatile";
    public static final int DEFAULT_TIMEOUT_SECONDS = 45;
    public static final String PLACEHOLDER_KEY = "YOUR_GROQ_API_KEY_HERE";

    private static final String PROP_API_KEY = "groq.api.key";
    private static final String PROP_MODEL = "groq.model";
    private static final String PROP_TIMEOUT = "groq.timeout.seconds";
    private static final String ENV_KEY = "GROQ_API_KEY";

    private final String apiKey;
    private final String model;
    private final int timeoutSeconds;

    public GroqConfig(String apiKey, String model, int timeoutSeconds) {
        this.apiKey = sanitizeKey(apiKey);
        this.model = (model != null && !model.isBlank()) ? model.trim() : DEFAULT_MODEL;
        this.timeoutSeconds = (timeoutSeconds > 0) ? timeoutSeconds : DEFAULT_TIMEOUT_SECONDS;
    }

    public static GroqConfig load() {
        return load(
                System.getenv(),
                Path.of("config", "groq.properties"),
                Path.of(System.getProperty("user.home"), ".prepai", "groq.properties")
        );
    }

    public static GroqConfig load(Map<String, String> env, Path workingDirConfig, Path userHomeConfig) {
        String key = null;
        String model = null;
        int timeout = DEFAULT_TIMEOUT_SECONDS;

        if (env != null && env.containsKey(ENV_KEY)) {
            String envVal = env.get(ENV_KEY);
            if (isValidKey(envVal)) {
                key = envVal.trim();
            }
        }

        Properties workingProps = loadProps(workingDirConfig);
        Properties userProps = loadProps(userHomeConfig);

        if (key == null) {
            String propKey = workingProps.getProperty(PROP_API_KEY);
            if (isValidKey(propKey)) {
                key = propKey.trim();
            }
        }
        if (key == null) {
            String propKey = userProps.getProperty(PROP_API_KEY);
            if (isValidKey(propKey)) {
                key = propKey.trim();
            }
        }

        String propModel = workingProps.getProperty(PROP_MODEL);
        if (propModel == null || propModel.isBlank()) {
            propModel = userProps.getProperty(PROP_MODEL);
        }
        if (propModel != null && !propModel.isBlank()) {
            model = propModel.trim();
        }

        String propTimeout = workingProps.getProperty(PROP_TIMEOUT);
        if (propTimeout == null || propTimeout.isBlank()) {
            propTimeout = userProps.getProperty(PROP_TIMEOUT);
        }
        if (propTimeout != null && !propTimeout.isBlank()) {
            try {
                timeout = Integer.parseInt(propTimeout.trim());
            } catch (NumberFormatException ignored) {
                timeout = DEFAULT_TIMEOUT_SECONDS;
            }
        }

        return new GroqConfig(key, model, timeout);
    }

    private static Properties loadProps(Path path) {
        Properties props = new Properties();
        if (path != null && Files.isRegularFile(path)) {
            try (InputStream in = new FileInputStream(path.toFile())) {
                props.load(in);
            } catch (IOException ignored) {
            }
        }
        return props;
    }

    private static String sanitizeKey(String raw) {
        if (!isValidKey(raw)) {
            return null;
        }
        return raw.trim();
    }

    private static boolean isValidKey(String raw) {
        if (raw == null) {
            return false;
        }
        String trimmed = raw.trim();
        return !trimmed.isEmpty() && !PLACEHOLDER_KEY.equalsIgnoreCase(trimmed);
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isEmpty();
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getModel() {
        return model;
    }

    public int getTimeoutSeconds() {
        return timeoutSeconds;
    }

    public String getMaskedApiKey() {
        if (!isConfigured()) {
            return "";
        }
        if (apiKey.length() <= 8) {
            return "********";
        }
        return apiKey.substring(0, 4) + "..." + apiKey.substring(apiKey.length() - 4);
    }

    @Override
    public String toString() {
        return "GroqConfig[configured=" + isConfigured()
                + ", model=" + model
                + ", timeoutSeconds=" + timeoutSeconds
                + ", key=" + getMaskedApiKey() + "]";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        GroqConfig that = (GroqConfig) o;
        return timeoutSeconds == that.timeoutSeconds
                && Objects.equals(apiKey, that.apiKey)
                && Objects.equals(model, that.model);
    }

    @Override
    public int hashCode() {
        return Objects.hash(apiKey, model, timeoutSeconds);
    }
}

