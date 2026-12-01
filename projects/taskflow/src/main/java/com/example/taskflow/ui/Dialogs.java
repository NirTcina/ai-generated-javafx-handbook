package com.example.taskflow.ui;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.stage.Window;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Optional;

/**
 * 对话框小工具：统一标题、owner 和异常展示方式。
 */
public final class Dialogs {

    private Dialogs() {
    }

    public static void showInfo(Window owner, String header, String content) {
        show(owner, Alert.AlertType.INFORMATION, header, content, null);
    }

    public static void showWarning(Window owner, String header, String content) {
        show(owner, Alert.AlertType.WARNING, header, content, null);
    }

    public static void showError(Window owner, String header, Throwable error) {
        StringWriter buffer = new StringWriter();
        error.printStackTrace(new PrintWriter(buffer));
        show(owner, Alert.AlertType.ERROR, header, error.getMessage(), buffer.toString());
    }

    public static Optional<ButtonType> confirm(Window owner, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, content, ButtonType.OK, ButtonType.CANCEL);
        alert.initOwner(owner);
        alert.setTitle(I18n.get("app.title"));
        alert.setHeaderText(header);
        return alert.showAndWait();
    }

    private static void show(Window owner, Alert.AlertType type, String header,
                             String content, String details) {
        Alert alert = new Alert(type);
        alert.initOwner(owner);
        alert.setTitle(I18n.get("app.title"));
        alert.setHeaderText(header);
        alert.setContentText(content == null ? "" : content);
        if (details != null) {
            TextArea area = new TextArea(details);
            area.setEditable(false);
            area.setWrapText(false);
            area.setPrefColumnCount(80);
            area.setPrefRowCount(16);
            alert.getDialogPane().setExpandableContent(area);
            alert.getDialogPane().setExpanded(false);
        }
        alert.showAndWait();
    }
}
