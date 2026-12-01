package com.example.taskflow.ui;

import com.example.taskflow.domain.model.Priority;
import com.example.taskflow.domain.model.Task;
import com.example.taskflow.domain.model.TaskStatus;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.ReadOnlyStringWrapper;

import java.time.LocalDate;

/**
 * TableView 的行模型。
 *
 * <p>为什么不让领域对象 Task 直接暴露 JavaFX 属性？因为领域层不应该依赖
 * javafx.beans。TaskRow 是“适配器”，把不可变的 Task 转成表格需要的可观察属性，
 * 这样领域模型仍然可以在无界面的单元测试中运行。</p>
 */
public final class TaskRow {

    private final Task task;
    private final ReadOnlyBooleanWrapper done = new ReadOnlyBooleanWrapper();
    private final ReadOnlyStringWrapper title = new ReadOnlyStringWrapper();
    private final ReadOnlyObjectWrapper<Priority> priority = new ReadOnlyObjectWrapper<>();
    private final ReadOnlyObjectWrapper<LocalDate> dueDate = new ReadOnlyObjectWrapper<>();
    private final ReadOnlyObjectWrapper<TaskStatus> status = new ReadOnlyObjectWrapper<>();
    private final ReadOnlyStringWrapper tags = new ReadOnlyStringWrapper();

    public TaskRow(Task task) {
        this.task = task;
        done.set(task.isDone());
        title.set(task.title());
        priority.set(task.priority());
        dueDate.set(task.dueDate());
        status.set(task.status());
        tags.set(String.join(" · ", task.tags()));
    }

    public Task task() {
        return task;
    }

    public ReadOnlyBooleanProperty doneProperty() {
        return done.getReadOnlyProperty();
    }

    public ReadOnlyStringProperty titleProperty() {
        return title.getReadOnlyProperty();
    }

    public ReadOnlyObjectProperty<Priority> priorityProperty() {
        return priority.getReadOnlyProperty();
    }

    public ReadOnlyObjectProperty<LocalDate> dueDateProperty() {
        return dueDate.getReadOnlyProperty();
    }

    public ReadOnlyObjectProperty<TaskStatus> statusProperty() {
        return status.getReadOnlyProperty();
    }

    public ReadOnlyStringProperty tagsProperty() {
        return tags.getReadOnlyProperty();
    }
}
