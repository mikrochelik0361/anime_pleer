package ru.mikro.animeplayer.util;

import java.util.Locale;
import java.util.ResourceBundle;
import java.util.prefs.Preferences;

public class LanguageManager {
    // Используем встроенное Java Preferences API для сохранения настроек в ОС
    private static final Preferences prefs = Preferences.userNodeForPackage(LanguageManager.class);
    private static Locale currentLocale;
    private static ResourceBundle currentBundle;

    static {
        // По умолчанию ставим русский "ru"
        String lang = prefs.get("language", "ru");
        currentLocale = new Locale(lang);
        currentBundle = ResourceBundle.getBundle("messages", currentLocale);
    }

    public static Locale getLocale() {
        return currentLocale;
    }

    public static ResourceBundle getBundle() {
        return currentBundle;
    }

    /**
     * Меняет язык приложения и сохраняет настройку.
     * @param lang Код языка ("ru" или "en")
     */
    public static void setLanguage(String lang) {
        prefs.put("language", lang);
        currentLocale = new Locale(lang);
        currentBundle = ResourceBundle.getBundle("messages", currentLocale);
    }
}