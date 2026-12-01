package com.example.taskflow.application;

import com.example.taskflow.domain.model.Priority;
import com.example.taskflow.domain.model.Task;
import com.example.taskflow.domain.model.TaskStatus;

import java.util.Locale;

/**
 * 任务筛选条件。字段为 null 表示“不限”。
 */
public record TaskFilter(String keyword, TaskStatus status, Priority priority) {

    public TaskFilter {
        keyword = keyword == null ? "" : keyword.strip().toLowerCase(Locale.ROOT);
    }

    /** 判断一个任务是否满足全部条件。 */
    public boolean matches(Task task) {
        if (status != null && task.status() != status) {
            return false;
        }
        if (priority != null && task.priority() != priority) {
            return false;
        }
        if (keyword.isEmpty()) {
            return true;
        }
        if (task.title().toLowerCase(Locale.ROOT).contains(keyword)) {
            return true;
        }
        if (task.description().toLowerCase(Locale.ROOT).contains(keyword)) {
            return true;
        }
        return task.tags().stream()
                .anyMatch(tag -> tag.toLowerCase(Locale.ROOT).contains(keyword));
    }
}
