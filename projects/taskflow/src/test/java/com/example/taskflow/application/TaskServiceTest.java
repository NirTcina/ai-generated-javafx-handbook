package com.example.taskflow.application;

import com.example.taskflow.domain.model.Priority;
import com.example.taskflow.domain.model.Task;
import com.example.taskflow.domain.model.TaskStatus;
import com.example.taskflow.infrastructure.persistence.InMemoryTaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskServiceTest {

    private static final Clock CLOCK =
            Clock.fixed(Instant.parse("2026-02-01T09:00:00Z"), ZoneId.of("Asia/Tokyo"));

    private TaskService service;

    @BeforeEach
    void setUp() {
        service = new TaskService(new InMemoryTaskRepository(), CLOCK);
    }

    @Test
    void createUsesTodoStatusAndClock() {
        Task task = service.create(draft("写第一章"));

        assertEquals(TaskStatus.TODO, task.status());
        assertEquals(Instant.parse("2026-02-01T09:00:00Z"), task.createdAt());
        assertEquals(1, service.findAll().size());
    }

    @Test
    void updateKeepsIdentityAndCreationTime() {
        Task created = service.create(draft("旧标题"));
        Task updated = service.update(created.id(),
                new TaskDraft("新标题", "补充说明", Priority.URGENT,
                        LocalDate.of(2026, 3, 1), Set.of("重要")));

        assertEquals(created.id(), updated.id());
        assertEquals(created.createdAt(), updated.createdAt());
        assertEquals("新标题", updated.title());
        assertEquals(Priority.URGENT, updated.priority());
        assertEquals(TaskStatus.TODO, updated.status());
    }

    @Test
    void toggleDoneMovesBetweenDoneAndTodo() {
        Task task = service.create(draft("切换状态"));

        assertTrue(service.toggleDone(task.id()).isDone());
        assertFalse(service.toggleDone(task.id()).isDone());
    }

    @Test
    void deleteRemovesTask() {
        Task task = service.create(draft("删除我"));
        service.delete(task.id());

        assertTrue(service.findAll().isEmpty());
    }

    @Test
    void collectsAllValidationErrors() {
        ValidationException error = assertThrows(ValidationException.class,
                () -> service.create(new TaskDraft("  ", "", Priority.LOW, null, Set.of())));

        assertTrue(error.errors().containsKey("title"));
    }

    @Test
    void statisticsCountsStatusesAndOverdue() {
        service.create(new TaskDraft("A", "", Priority.LOW,
                LocalDate.of(2026, 1, 1), Set.of()));
        Task done = service.create(draft("B"));
        service.toggleDone(done.id());

        TaskStatistics stats = service.statistics(LocalDate.of(2026, 2, 1));

        assertEquals(2, stats.total());
        assertEquals(1, stats.todo());
        assertEquals(1, stats.done());
        assertEquals(1, stats.overdue());
        assertEquals(0.5, stats.completionRate(), 0.0001);
    }

    private static TaskDraft draft(String title) {
        return new TaskDraft(title, "", Priority.MEDIUM,
                LocalDate.of(2026, 2, 15), Set.of());
    }
}
