package com.example.taskflow.application;

import com.example.taskflow.domain.model.Priority;

import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * 新建 / 编辑任务时，界面层传给应用层的“草稿”对象。
 *
 * <p>它不包含 id、状态、创建时间等由系统维护的字段，
 * 因此比直接暴露 Task 更能表达“用户这次想改什么”。</p>
 */
public record TaskDraft(
        String title,
        String description,
        Priority priority,
        LocalDate dueDate,
        Set<String> tags) {

    public TaskDraft {
        title = title == null ? "" : title.strip();
        description = description == null ? "" : description.strip();
        priority = priority == null ? Priority.MEDIUM : priority;
        tags = tags == null ? Set.of() : Set.copyOf(new LinkedHashSet<>(tags));
    }
}
