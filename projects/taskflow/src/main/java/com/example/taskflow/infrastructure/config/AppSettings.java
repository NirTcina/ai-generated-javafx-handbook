package com.example.taskflow.infrastructure.config;

import java.util.Objects;
import java.util.prefs.Preferences;

/**
 * 轻量级用户设置，使用 JDK 自带的 Preferences API 保存。
 *
 * <p>Preferences 适合保存“主题、窗口大小、上次选择的目录”这类小配置；
 * 任务数据本身仍然放在 JSON 文件里，避免把业务数据混进注册表。</p>
 */
public final class AppSettings {

    private static final String KEY_DARK_THEME = "ui.darkTheme";

    private final Preferences preferences;

    public AppSettings() {
        this(Preferences.userNodeForPackage(AppSettings.class));
    }

    public AppSettings(Preferences preferences) {
        this.preferences = Objects.requireNonNull(preferences, "preferences");
    }

    public boolean isDarkTheme() {
        return preferences.getBoolean(KEY_DARK_THEME, false);
    }

    public void setDarkTheme(boolean darkTheme) {
        preferences.putBoolean(KEY_DARK_THEME, darkTheme);
    }
}
