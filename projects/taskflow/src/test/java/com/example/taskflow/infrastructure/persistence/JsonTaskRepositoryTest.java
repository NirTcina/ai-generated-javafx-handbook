package com.example.taskflow.infrastructure.persistence;

import com.example.taskflow.domain.model.Priority;
import com.example.taskflow.domain.model.Task;
import com.example.taskflow.domain.model.TaskStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonTaskRepositoryTest {

    @TempDir
    Path tempDir;

    @Test
    void savesAndLoadsTasks() {
        Path file = tempDir.resolve("data/tasks.json");
        JsonTaskRepository repository = new JsonTaskRepository(file);
        Task task = sampleTask("id-1");

        repository.save(task);

        JsonTaskRepository reopened = new JsonTaskRepository(file);
        assertEquals(1, reopened.findAll().size());
        assertEquals("写测试", reopened.findById("id-1").orElseThrow().title());
        assertTrue(Files.exists(file));
    }

    @Test
    void updatesExistingTaskInsteadOfDuplicating() {
        JsonTaskRepository repository = new JsonTaskRepository(tempDir.resolve("tasks.json"));
        Task task = sampleTask("id-1");
        repository.save(task);
        repository.save(task.withStatus(TaskStatus.DONE, Instant.parse("2026-01-02T00:00:00Z")));

        assertEquals(1, repository.findAll().size());
        assertEquals(TaskStatus.DONE, repository.findAll().get(0).status());
    }

    @Test
    void backsUpCorruptFileAndStartsEmpty() throws Exception {
        Path file = tempDir.resolve("tasks.json");
        Files.writeString(file, "{not-json", StandardCharsets.UTF_8);
        JsonTaskRepository repository = new JsonTaskRepository(file);

        assertTrue(repository.findAll().isEmpty());
        try (Stream<Path> files = Files.list(tempDir)) {
            assertTrue(files.anyMatch(path -> path.getFileName().toString().contains(".corrupt-")));
        }
    }

    private static Task sampleTask(String id) {
        Instant now = Instant.parse("2026-01-01T00:00:00Z");
        return new Task(id, "写测试", "覆盖 JSON 读写", Priority.HIGH,
                LocalDate.of(2026, 1, 20), TaskStatus.TODO,
                Set.of("test", "java"), now, now);
    }
}
