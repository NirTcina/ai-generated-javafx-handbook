package com.example.taskflow.application;

/**
 * 按 id 操作任务，但任务已经不存在（例如被另一个窗口删除）。
 */
public final class TaskNotFoundException extends RuntimeException {

    public TaskNotFoundException(String id) {
        super("找不到任务：" + id);
    }
}
