package com.example.taskflow.application;

import com.example.taskflow.domain.model.Task;
import com.example.taskflow.domain.model.TaskStatus;

import java.time.LocalDate;
import java.util.List;

/**
 * 首页统计数据。使用 record 表达“只读的数据快照”。
 */
public record TaskStatistics(
        int total,
        int todo,
        int inProgress,
        int done,
        int overdue) {

    public static TaskStatistics from(List<Task> tasks, LocalDate today) {
        int todo = 0;
        int inProgress = 0;
        int done = 0;
        int overdue = 0;
        for (Task task : tasks) {
            switch (task.status()) {
                case TODO -> todo++;
                case IN_PROGRESS -> inProgress++;
                case DONE -> done++;
            }
            if (task.isOverdue(today)) {
                overdue++;
            }
        }
        return new TaskStatistics(tasks.size(), todo, inProgress, done, overdue);
    }

    public double completionRate() {
        return total == 0 ? 0.0 : (double) done / total;
    }
}
