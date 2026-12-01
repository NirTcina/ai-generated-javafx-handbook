package com.example.taskflow.application;

import com.example.taskflow.domain.model.Priority;
import com.example.taskflow.domain.model.Task;
import com.example.taskflow.domain.model.TaskStatus;
import com.example.taskflow.domain.repository.TaskRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * 任务应用服务（Application Service）。
 *
 * <p>它编排“校验 -> 构造领域对象 -> 调用仓储 -> 返回结果”的用例流程，
 * 不直接接触 JavaFX 控件，也不直接读写文件。这样同一套业务逻辑
 * 既能被桌面界面调用，也能被命令行、测试或未来的 Web 接口复用。</p>
 */
public final class TaskService {

    /** 默认排序：未完成在前，截止日期近的在前，优先级高的在前。 */
    private static final Comparator<Task> DEFAULT_ORDER =
            Comparator.comparing(Task::status)
                    .thenComparing(Task::dueDate, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(Task::priority, Comparator.reverseOrder());

    private final TaskRepository repository;
    private final Clock clock;

    public TaskService(TaskRepository repository, Clock clock) {
        this.repository = Objects.requireNonNull(repository, "repository");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** 查询全部任务，并按默认规则排序。 */
    public List<Task> findAll() {
        return repository.findAll().stream().sorted(DEFAULT_ORDER).toList();
    }

    public Optional<Task> findById(String id) {
        return repository.findById(id);
    }

    /** 新建任务。 */
    public Task create(TaskDraft draft) {
        validate(draft);
        Instant now = Instant.now(clock);
        Task task = new Task(
                UUID.randomUUID().toString(),
                draft.title(),
                draft.description(),
                draft.priority(),
                draft.dueDate(),
                TaskStatus.TODO,
                draft.tags(),
                now,
                now);
        repository.save(task);
        return task;
    }

    /** 更新任务的可编辑字段，保留 id、状态、创建时间。 */
    public Task update(String id, TaskDraft draft) {
        validate(draft);
        Task existing = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        Task updated = existing.withDetails(
                draft.title(),
                draft.description(),
                draft.priority(),
                draft.dueDate(),
                draft.tags(),
                Instant.now(clock));
        repository.save(updated);
        return updated;
    }

    /** 在“已完成”和“待办”之间切换；进行中的任务切换后视为完成。 */
    public Task toggleDone(String id) {
        Task existing = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        TaskStatus next = existing.isDone() ? TaskStatus.TODO : TaskStatus.DONE;
        Task updated = existing.withStatus(next, Instant.now(clock));
        repository.save(updated);
        return updated;
    }

    /** 把任务标记为指定状态。 */
    public Task changeStatus(String id, TaskStatus status) {
        Task existing = repository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
        Task updated = existing.withStatus(status, Instant.now(clock));
        repository.save(updated);
        return updated;
    }

    public void delete(String id) {
        repository.deleteById(id);
    }

    public TaskStatistics statistics(LocalDate today) {
        return TaskStatistics.from(repository.findAll(), today);
    }

    /**
     * 一次性收集所有字段错误，而不是遇到第一个错误就抛出。
     * 这样用户能在一个对话框里看到全部问题。
     */
    private void validate(TaskDraft draft) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (draft.title().isBlank()) {
            errors.put("title", "标题不能为空");
        } else if (draft.title().length() > Task.MAX_TITLE_LENGTH) {
            errors.put("title", "标题不能超过 " + Task.MAX_TITLE_LENGTH + " 个字符");
        }
        if (draft.description().length() > Task.MAX_DESCRIPTION_LENGTH) {
            errors.put("description", "描述不能超过 " + Task.MAX_DESCRIPTION_LENGTH + " 个字符");
        }
        if (draft.tags().size() > Task.MAX_TAG_COUNT) {
            errors.put("tags", "标签不能超过 " + Task.MAX_TAG_COUNT + " 个");
        }
        boolean hasTooLongTag = draft.tags().stream()
                .anyMatch(tag -> tag.length() > Task.MAX_TAG_LENGTH);
        if (hasTooLongTag) {
            errors.put("tags", "单个标签不能超过 " + Task.MAX_TAG_LENGTH + " 个字符");
        }
        if (draft.priority() == null) {
            errors.put("priority", "请选择优先级");
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
