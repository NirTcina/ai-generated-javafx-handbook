package com.example.taskflow;

import com.example.taskflow.ui.Dialogs;
import com.example.taskflow.ui.I18n;
import com.example.taskflow.ui.ThemeManager;
import com.example.taskflow.ui.UiLoader;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * JavaFX 应用入口。
 *
 * <p>start() 只做四件事：组装依赖、加载界面、应用主题、显示 Stage。
 * 任何具体的业务逻辑都不应该出现在这里。</p>
 */
public final class TaskFlowApp extends Application {

    private static final Logger LOG = Logger.getLogger(TaskFlowApp.class.getName());

    @Override
    public void start(Stage stage) {
        try {
            AppContext context = AppContext.createDefault();
            Parent root = new UiLoader(context).loadMain();
            Scene scene = new Scene(root, 1_120, 720);
            ThemeManager.apply(scene, context.settings().isDarkTheme());

            stage.setTitle(I18n.get("app.title"));
            stage.setMinWidth(960);
            stage.setMinHeight(600);
            stage.setScene(scene);
            stage.show();
        } catch (Exception error) {
            LOG.log(Level.SEVERE, "应用启动失败", error);
            Dialogs.showError(null, I18n.get("error.startup"), error);
            Platform.exit();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
