package com.example.taskflow.domain.model;

/**
 * 任务状态。TODO -> IN_PROGRESS -> DONE 也是业务上的自然顺序。
 */
public enum TaskStatus {
    TODO,
    IN_PROGRESS,
    DONE;

    public boolean isOpen() {
        return this != DONE;
    }
}
