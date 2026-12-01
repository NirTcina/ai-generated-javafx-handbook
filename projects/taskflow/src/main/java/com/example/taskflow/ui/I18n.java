package com.example.taskflow.ui;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * 国际化入口。FXML 中的 %key 由 FXMLLoader 使用同一个 ResourceBundle 解析，
 * Java 代码中的动态文本则通过本类获取。
 */
public final class I18n {

    private static final ResourceBundle BUNDLE =
            ResourceBundle.getBundle("com.example.taskflow.i18n.messages", Locale.getDefault());

    private I18n() {
    }

    public static String get(String key) {
        return BUNDLE.getString(key);
    }

    public static ResourceBundle bundle() {
        return BUNDLE;
    }
}
