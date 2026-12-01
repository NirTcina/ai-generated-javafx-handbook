package com.example.taskflow.infrastructure.config;

import java.nio.file.Path;
import java.util.Locale;

/**
 * 应用的跨平台路径规则。
 *
 * <p>不要把数据写到程序安装目录：Windows 的 Program Files、macOS 的
 * .app 包内部通常不可写，而且升级时会被覆盖。正确做法是使用当前用户的
 * 应用数据目录。</p>
 */
public record AppPaths(Path dataDir, Path dataFile) {

    public AppPaths {
        dataDir = dataDir.toAbsolutePath().normalize();
        dataFile = dataFile.toAbsolutePath().normalize();
    }

    /** 按操作系统选择合适的数据目录。 */
    public static AppPaths defaults() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String userHome = System.getProperty("user.home");
        Path dir;
        if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            Path base = appData == null || appData.isBlank()
                    ? Path.of(userHome, "AppData", "Roaming")
                    : Path.of(appData);
            dir = base.resolve("TaskFlow");
        } else if (os.contains("mac")) {
            dir = Path.of(userHome, "Library", "Application Support", "TaskFlow");
        } else {
            String xdgDataHome = System.getenv("XDG_DATA_HOME");
            Path base = xdgDataHome == null || xdgDataHome.isBlank()
                    ? Path.of(userHome, ".local", "share")
                    : Path.of(xdgDataHome);
            dir = base.resolve("taskflow");
        }
        return of(dir);
    }

    /** 测试或便携模式可以显式指定目录。 */
    public static AppPaths of(Path dataDir) {
        return new AppPaths(dataDir, dataDir.resolve("tasks.json"));
    }
}
