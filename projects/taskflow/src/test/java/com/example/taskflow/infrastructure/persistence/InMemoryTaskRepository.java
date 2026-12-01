package com.example.taskflow.infrastructure.persistence;

import com.example.taskflow.domain.model.Task;
import com.example.taskflow.domain.repository.TaskRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 测试替身：不碰文件系统，行为与真实仓储保持一致。
 */
public final class InMemoryTaskRepository implements TaskRepository {

    private final Map<String, Task> tasks = new LinkedHashMap<>();

    @Override
    public synchronized List<Task> findAll() {
        return new ArrayList<>(tasks.values());
    }

    @Override
    public synchronized Optional<Task> findById(String id) {
        return Optional.ofNullable(tasks.get(id));
    }

    @Override
    public synchronized void save(Task task) {
        tasks.put(task.id(), task);
    }

    @Override
    public synchronized void deleteById(String id) {
        tasks.remove(id);
    }
}
