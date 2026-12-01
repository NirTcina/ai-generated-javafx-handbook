package com.example.taskflow.infrastructure.persistence;

import com.example.taskflow.domain.model.Task;

import java.util.List;

/**
 * JSON 文件的根对象。
 *
 * <p>单独包一层 version 字段，是为了将来数据结构升级时能识别旧文件并迁移。
 * 如果直接把 List&lt;Task&gt; 写进文件，未来就没法在不破坏兼容性的情况下扩展。</p>
 */
public record TaskStore(int version, List<Task> tasks) {

    public static final int CURRENT_VERSION = 1;

    public TaskStore {
        tasks = tasks == null ? List.of() : List.copyOf(tasks);
    }

    public static TaskStore empty() {
        return new TaskStore(CURRENT_VERSION, List.of());
    }
}
