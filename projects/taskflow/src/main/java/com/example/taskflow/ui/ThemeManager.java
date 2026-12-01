package com.example.taskflow.ui;

import javafx.scene.Scene;

import java.net.URL;

/**
 * 负责给 Scene 挂载样式表。切换主题时整体替换，避免同一个 CSS 被重复加载。
 */
public final class ThemeManager {

    private static final String BASE_CSS = "/com/example/taskflow/ui/app.css";
    private static final String DARK_CSS = "/com/example/taskflow/ui/dark.css";

    private ThemeManager() {
    }

    public static void apply(Scene scene, boolean dark) {
        scene.getStylesheets().setAll(resource(BASE_CSS));
        if (dark) {
            scene.getStylesheets().add(resource(DARK_CSS));
        }
    }

    private static String resource(String path) {
        URL url = ThemeManager.class.getResource(path);
        if (url == null) {
            throw new IllegalStateException("找不到样式表：" + path);
        }
        return url.toExternalForm();
    }
}
