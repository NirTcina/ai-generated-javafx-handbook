package com.example.taskflow.infrastructure.persistence;

import com.example.taskflow.domain.model.Task;
import com.example.taskflow.domain.repository.TaskRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 用 JSON 文件保存任务。
 *
 * <p>关键设计：</p>
 * <ol>
 *   <li>写完临时文件再原子替换，避免程序崩溃时留下半个 JSON；</li>
 *   <li>文件损坏时先备份再以空数据启动，避免用户数据被静默覆盖；</li>
 *   <li>所有公开方法加 synchronized，保证同一进程内不会并发写坏文件。</li>
 * </ol>
 */
public final class JsonTaskRepository implements TaskRepository {

    private static final Logger LOG = Logger.getLogger(JsonTaskRepository.class.getName());

    private final Path file;
    private final ObjectMapper mapper;

    public JsonTaskRepository(Path file) {
        this.file = Objects.requireNonNull(file, "file").toAbsolutePath().normalize();
        this.mapper = new ObjectMapper()
                .registerModule(new JavaTimeModule())
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .enable(SerializationFeature.INDENT_OUTPUT);
    }

    @Override
    public synchronized List<Task> findAll() {
        return readStore().tasks();
    }

    @Override
    public synchronized Optional<Task> findById(String id) {
        return readStore().tasks().stream()
                .filter(task -> task.id().equals(id))
                .findFirst();
    }

    @Override
    public synchronized void save(Task task) {
        Objects.requireNonNull(task, "task");
        List<Task> tasks = new ArrayList<>(readStore().tasks());
        tasks.removeIf(existing -> existing.id().equals(task.id()));
        tasks.add(task);
        writeStore(new TaskStore(TaskStore.CURRENT_VERSION, tasks));
    }

    @Override
    public synchronized void deleteById(String id) {
        List<Task> tasks = new ArrayList<>(readStore().tasks());
        boolean removed = tasks.removeIf(task -> task.id().equals(id));
        if (removed) {
            writeStore(new TaskStore(TaskStore.CURRENT_VERSION, tasks));
        }
    }

    private TaskStore readStore() {
        if (!Files.exists(file)) {
            return TaskStore.empty();
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            TaskStore store = mapper.readValue(reader, TaskStore.class);
            if (store.version() > TaskStore.CURRENT_VERSION) {
                throw new RepositoryException(
                        "数据文件版本过新：" + store.version() + "，请升级 TaskFlow", null);
            }
            return store;
        } catch (JsonProcessingException e) {
            backupCorruptFile();
            LOG.log(Level.SEVERE, "任务文件不是合法 JSON，已备份并以空数据启动", e);
            return TaskStore.empty();
        } catch (IOException e) {
            throw new RepositoryException("读取任务文件失败：" + file, e);
        }
    }

    private void writeStore(TaskStore store) {
        try {
            Path parent = file.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Path temp = Files.createTempFile(parent, "tasks-", ".tmp");
            try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8,
                    StandardOpenOption.TRUNCATE_EXISTING)) {
                mapper.writerWithDefaultPrettyPrinter().writeValue(writer, store);
            }
            try {
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                // 某些文件系统（例如部分网络盘）不支持原子移动，退化为普通替换。
                Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new RepositoryException("保存任务文件失败：" + file, e);
        }
    }

    private void backupCorruptFile() {
        try {
            Path backup = file.resolveSibling(file.getFileName() + ".corrupt-" + System.currentTimeMillis());
            Files.move(file, backup, StandardCopyOption.REPLACE_EXISTING);
            LOG.warning("损坏的数据文件已备份到：" + backup);
        } catch (IOException e) {
            LOG.log(Level.SEVERE, "备份损坏的数据文件失败", e);
        }
    }
}
