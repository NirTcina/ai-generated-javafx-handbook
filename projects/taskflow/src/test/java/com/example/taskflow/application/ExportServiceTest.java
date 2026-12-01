package com.example.taskflow.application;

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
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ExportServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void escapesCommasAndQuotes() throws Exception {
        Task task = new Task("id-1", "标题,带逗号", "他说\"你好\"",
                Priority.HIGH, LocalDate.of(2026, 1, 20), TaskStatus.TODO,
                Set.of("a,b"), Instant.parse("2026-01-01T00:00:00Z"),
                Instant.parse("2026-01-01T00:00:00Z"));
        Path file = tempDir.resolve("out/tasks.csv");

        new ExportService().exportCsv(List.of(task), file);

        String content = Files.readString(file, StandardCharsets.UTF_8);
        assertTrue(content.startsWith("\uFEFF"));
        assertTrue(content.contains("\"标题,带逗号\""));
        assertTrue(content.contains("\"他说\"\"你好\"\"\""));
    }
}
