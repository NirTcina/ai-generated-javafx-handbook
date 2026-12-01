package com.example.taskflow;

import com.example.taskflow.application.ExportService;
import com.example.taskflow.application.TaskService;
import com.example.taskflow.domain.repository.TaskRepository;
import com.example.taskflow.infrastructure.config.AppPaths;
import com.example.taskflow.infrastructure.config.AppSettings;
import com.example.taskflow.infrastructure.persistence.JsonTaskRepository;

import java.time.Clock;
import java.util.Objects;

/**
 * 应用级依赖容器（手工依赖注入）。
 *
 * <p>对于这种规模的桌面应用，引入 Spring 之类的容器反而增加启动时间和
 * 模块化难度。把对象在图中的“组装”集中在一个类里，已经足够清晰，
 * 并且测试时也能很方便地替换实现。</p>
 */
public final class AppContext {

    private final TaskService taskService;
    private final ExportService exportService;
    private final AppSettings settings;
    private final AppPaths paths;

    public AppContext(TaskService taskService, ExportService exportService,
                      AppSettings settings, AppPaths paths) {
        this.taskService = Objects.requireNonNull(taskService, "taskService");
        this.exportService = Objects.requireNonNull(exportService, "exportService");
        this.settings = Objects.requireNonNull(settings, "settings");
        this.paths = Objects.requireNonNull(paths, "paths");
    }

    /** 生产环境的组装：JSON 仓储 + 系统时钟 + 用户偏好。 */
    public static AppContext createDefault() {
        AppPaths paths = AppPaths.defaults();
        TaskRepository repository = new JsonTaskRepository(paths.dataFile());
        TaskService taskService = new TaskService(repository, Clock.systemDefaultZone());
        return new AppContext(taskService, new ExportService(), new AppSettings(), paths);
    }

    public TaskService taskService() {
        return taskService;
    }

    public ExportService exportService() {
        return exportService;
    }

    public AppSettings settings() {
        return settings;
    }

    public AppPaths paths() {
        return paths;
    }
}
