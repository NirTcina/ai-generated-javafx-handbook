package com.example.taskflow.domain.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TaskTest {

    private static final Instant NOW = Instant.parse("2026-01-01T00:00:00Z");

    @Test
    void normalizesTextAndTags() {
        Task task = new Task("id-1", "  写教程  ", "  内容  ",
                Priority.HIGH, LocalDate.of(2026, 1, 10), TaskStatus.TODO,
                Set.of(" JavaFX ", "写作"), NOW, NOW);

        assertEquals("写教程", task.title());
        assertEquals("内容", task.description());
        assertEquals(Set.of("JavaFX", "写作"), task.tags());
    }

    @Test
    void rejectsBlankTitle() {
        assertThrows(IllegalArgumentException.class, () -> new Task(
                "id-1", "  ", "", Priority.LOW, null, TaskStatus.TODO,
                Set.of(), NOW, NOW));
    }

    @Test
    void detectsOverdueTask() {
        Task task = new Task("id-1", "标题", "", Priority.LOW,
                LocalDate.of(2026, 1, 1), TaskStatus.TODO, Set.of(), NOW, NOW);

        assertTrue(task.isOverdue(LocalDate.of(2026, 1, 2)));
        assertFalse(task.withStatus(TaskStatus.DONE, NOW).isOverdue(LocalDate.of(2026, 1, 2)));
    }

    @Test
    void rejectsTooManyTags() {
        Set<String> tags = Set.of("1", "2", "3", "4", "5", "6", "7", "8", "9");
        assertThrows(IllegalArgumentException.class, () -> new Task(
                "id-1", "标题", "", Priority.LOW, null, TaskStatus.TODO,
                tags, NOW, NOW));
    }
}
