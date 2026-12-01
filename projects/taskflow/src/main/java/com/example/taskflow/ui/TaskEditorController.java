package com.example.taskflow.ui;

import com.example.taskflow.application.TaskDraft;
import com.example.taskflow.domain.model.Priority;
import com.example.taskflow.domain.model.Task;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 任务编辑对话框的 Controller。
 *
 * <p>它只负责“控件 ↔ TaskDraft”的转换和即时校验，不直接调用 Service。
 * 保存动作由 MainController 在对话框关闭后统一执行，职责更单一。</p>
 */
public final class TaskEditorController {

    @FXML
    private TextField titleField;
    @FXML
    private TextArea descriptionArea;
    @FXML
    private ComboBox<Priority> priorityBox;
    @FXML
    private DatePicker dueDatePicker;
    @FXML
    private TextField tagsField;
    @FXML
    private Label errorLabel;

    @FXML
    public void initialize() {
        priorityBox.getItems().setAll(Priority.values());
        priorityBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Priority priority) {
                return priority == null ? "" : I18n.get("priority." + priority.name());
            }

            @Override
            public Priority fromString(String text) {
                return null;
            }
        });
        priorityBox.setValue(Priority.MEDIUM);
        dueDatePicker.setValue(LocalDate.now().plusDays(7));
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }

    /** 由 UiLoader 在对话框显示前调用；task 为 null 表示新建。 */
    public void setTask(Task task) {
        if (task == null) {
            titleField.clear();
            descriptionArea.clear();
            priorityBox.setValue(Priority.MEDIUM);
            dueDatePicker.setValue(LocalDate.now().plusDays(7));
            tagsField.clear();
            return;
        }
        titleField.setText(task.title());
        descriptionArea.setText(task.description());
        priorityBox.setValue(task.priority());
        dueDatePicker.setValue(task.dueDate());
        tagsField.setText(String.join(", ", task.tags()));
    }

    /** 对话框“保存”按钮的事件过滤器会先调用本方法。 */
    public boolean validateInput() {
        String message = null;
        if (titleField.getText() == null || titleField.getText().isBlank()) {
            message = I18n.get("validation.titleRequired");
        } else if (titleField.getText().strip().length() > Task.MAX_TITLE_LENGTH) {
            message = I18n.get("validation.titleTooLong");
        } else if (descriptionArea.getText() != null
                && descriptionArea.getText().length() > Task.MAX_DESCRIPTION_LENGTH) {
            message = I18n.get("validation.descriptionTooLong");
        } else if (parseTags().size() > Task.MAX_TAG_COUNT) {
            message = I18n.get("validation.tooManyTags");
        } else if (parseTags().stream().anyMatch(tag -> tag.length() > Task.MAX_TAG_LENGTH)) {
            message = I18n.get("validation.tagTooLong");
        }

        if (message != null) {
            showError(message);
            if (titleField.getText() == null || titleField.getText().isBlank()) {
                titleField.requestFocus();
            }
            return false;
        }
        hideError();
        return true;
    }

    public TaskDraft toDraft() {
        return new TaskDraft(
                titleField.getText(),
                descriptionArea.getText(),
                priorityBox.getValue(),
                dueDatePicker.getValue(),
                parseTags());
    }

    private Set<String> parseTags() {
        String raw = tagsField.getText();
        if (raw == null || raw.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(raw.split("[,，]"))
                .map(String::strip)
                .filter(tag -> !tag.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void hideError() {
        errorLabel.setText("");
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}
