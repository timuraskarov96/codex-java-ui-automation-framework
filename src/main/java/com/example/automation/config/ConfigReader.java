package com.example.automation.config;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.util.Locale;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Читает и проверяет настройки UI Automation Framework. */
public final class ConfigReader {

    private static final String CONFIG_FILE = "config.properties";
    private static final Pattern BROWSER_SIZE_PATTERN = Pattern.compile("^(\\d+)x(\\d+)$");
    // Файл читается один раз при первой загрузке класса; настройки далее берутся из этой копии.
    private static final Properties PROPERTIES = loadProperties();

    private ConfigReader() {
    }

    public static String getBaseUrl() {
        String value = getRequiredValue("base.url");
        URI uri;

        try {
            uri = URI.create(value);
        } catch (IllegalArgumentException exception) {
            throw invalidValue("base.url", value, "абсолютный HTTP или HTTPS URL с непустым хостом", exception);
        }

        String scheme = uri.getScheme();
        boolean supportedScheme = "http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme);
        boolean validPort = uri.getPort() <= 65535;
        if (!uri.isAbsolute() || !supportedScheme || uri.getHost() == null || uri.getHost().isBlank() || !validPort) {
            throw invalidValue("base.url", value, "абсолютный HTTP или HTTPS URL с непустым хостом");
        }

        return value;
    }

    public static String getBrowser() {
        String value = getRequiredValue("browser");
        String browser = value.toLowerCase(Locale.ROOT);

        if (!"chrome".equals(browser)) {
            throw invalidValue("browser", value, "единственное поддерживаемое значение: chrome");
        }

        return browser;
    }

    public static boolean isHeadless() {
        String value = getRequiredValue("headless");

        if ("true".equalsIgnoreCase(value)) {
            return true;
        }
        if ("false".equalsIgnoreCase(value)) {
            return false;
        }

        throw invalidValue("headless", value, "true или false");
    }

    public static long getTimeoutMillis() {
        return getPositiveLong("timeout");
    }

    public static long getPageLoadTimeoutMillis() {
        return getPositiveLong("page.load.timeout");
    }

    public static BrowserSize getBrowserSize() {
        String value = getRequiredValue("browser.size");
        Matcher matcher = BROWSER_SIZE_PATTERN.matcher(value);

        if (!matcher.matches()) {
            throw invalidValue("browser.size", value, "размер в формате WIDTHxHEIGHT, например 1920x1080");
        }

        try {
            int width = Integer.parseInt(matcher.group(1));
            int height = Integer.parseInt(matcher.group(2));
            if (width <= 0 || height <= 0) {
                throw invalidValue("browser.size", value, "две положительные целые величины в формате WIDTHxHEIGHT");
            }
            return new BrowserSize(width, height);
        } catch (NumberFormatException exception) {
            throw invalidValue("browser.size", value, "две положительные целые величины в формате WIDTHxHEIGHT", exception);
        }
    }

    private static Properties loadProperties() {
        InputStream resource = ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_FILE);
        if (resource == null) {
            throw new IllegalStateException("Обязательный файл конфигурации не найден в classpath: " + CONFIG_FILE);
        }

        Properties properties = new Properties();
        try (InputStream input = resource) {
            properties.load(input);
        } catch (IOException exception) {
            throw new IllegalStateException("Не удалось загрузить файл конфигурации: " + CONFIG_FILE, exception);
        }

        return properties;
    }

    private static String getRequiredValue(String key) {
        // Системное свойство имеет приоритет; пустое переопределение не заменяется значением из файла.
        String value = System.getProperty(key);
        if (value == null) {
            value = PROPERTIES.getProperty(key);
        }

        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Обязательный параметр конфигурации не задан или пуст: " + key);
        }

        return value.trim();
    }

    private static long getPositiveLong(String key) {
        String value = getRequiredValue(key);

        try {
            long number = Long.parseLong(value);
            if (number <= 0) {
                throw invalidValue(key, value, "положительное целое число миллисекунд");
            }
            return number;
        } catch (NumberFormatException exception) {
            throw invalidValue(key, value, "положительное целое число миллисекунд", exception);
        }
    }

    private static IllegalArgumentException invalidValue(String key, String value, String expected) {
        return invalidValue(key, value, expected, null);
    }

    private static IllegalArgumentException invalidValue(
            String key, String value, String expected, RuntimeException cause) {
        String message = "Некорректное значение параметра '" + key + "': '" + value
                + "'. Ожидается: " + expected + ".";
        return new IllegalArgumentException(message, cause);
    }

    public record BrowserSize(int width, int height) {
        public BrowserSize {
            if (width <= 0 || height <= 0) {
                throw new IllegalArgumentException("Ширина и высота браузера должны быть положительными числами.");
            }
        }
    }
}
