package com.example.taskflow.ui;

import com.example.taskflow.AppContext;
import com.example.taskflow.application.TaskDraft;
import com.example.taskflow.domain.model.Task;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.layout.Region;
import javafx.stage.Window;

import java.io.IOException;
import java.util.Objects;

/**
 * FXML 加载器。
 *
 * <p>通过 setControllerFactory 把 AppContext 注入 Controller，
 * 这样 Controller 可以有带参数的构造器，不必使用静态单例或全局变量。</p>
 */
public final class UiLoader {

    private final AppContext context;

    public UiLoader(AppContext context) {
        this.context = Objects.requireNonNull(context, "context");
    }

    public Parent loadMain() throws IOException {
        FXMLLoader loader = new FXMLLoader(
                UiLoader.class.getResource("/com/example/taskflow/ui/MainView.fxml"),
                I18n.bundle());
        loader.setControllerFactory(this::createController);
        return loader.load();
    }

    /**
     * 创建“新建 / 编辑任务”对话框。
     *
     * @param owner  父窗口，保证对话框居中并阻塞正确
     * @param task   为 null 时表示新建
     */
    public Dialog<TaskDraft> createEditorDialog(Window owner, Task task) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                UiLoader.class.getResource("/com/example/taskflow/ui/TaskEditorView.fxml"),
                I18n.bundle());
        loader.setControllerFactory(type -> new TaskEditorController());
        DialogPane pane = loader.load();
        TaskEditorController controller = loader.getController();
        controller.setTask(task);

        pane.getButtonTypes().setAll(ButtonType.OK, ButtonType.CANCEL);
        Button okButton = (Button) pane.lookupButton(ButtonType.OK);
        Button cancelButton = (Button) pane.lookupButton(ButtonType.CANCEL);
        okButton.setText(I18n.get("button.save"));
        cancelButton.setText(I18n.get("button.cancel"));

        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, event -> {
            if (!controller.validateInput()) {
                event.consume();
            }
        });

        Dialog<TaskDraft> dialog = new Dialog<>();
        dialog.initOwner(owner);
        dialog.setTitle(task == null
                ? I18n.get("dialog.newTask")
                : I18n.get("dialog.editTask"));
        dialog.setDialogPane(pane);
        if (owner != null && owner.getScene() != null) {
            pane.getStylesheets().setAll(owner.getScene().getStylesheets());
        }
        dialog.setResultConverter(button -> button == ButtonType.OK ? controller.toDraft() : null);
        return dialog;
    }

    private Object createController(Class<?> type) {
        if (type == MainController.class) {
            return new MainController(context);
        }
        if (type == TaskEditorController.class) {
            return new TaskEditorController();
        }
        throw new IllegalArgumentException("未知的 Controller 类型：" + type.getName());
    }
}
