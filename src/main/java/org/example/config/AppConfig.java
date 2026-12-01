package org.example.config;

import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

/** Загружает настройки приложения. */
public class AppConfig {
    private final Properties properties = new Properties();

    public AppConfig() {
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("app.properties")) {
            if (input == null) {
                throw new IllegalStateException("app.properties not found");
            }
            properties.load(input);
        } catch (Exception e) {
            throw new RuntimeException("Configuration loading error", e);
        }
    }

    /** Возвращает список ключевых слов для поиска. */
    public List<String> getKeywords() {
        return Arrays.asList(properties.getProperty(
                "git.search.keywords", "FIX:,BUG:,HOTFIX:").split(","));
    }

    /** Возвращает формат отчёта. */
    public String getOutputFormat() {
        return properties.getProperty("output.format", "JSON");
    }
}