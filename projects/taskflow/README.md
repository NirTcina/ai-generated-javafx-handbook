# TaskFlow

TaskFlow 是《JavaFX 教程：从第一个窗口到跨平台桌面应用》的配套项目，一个本地优先的任务管理器。

## 功能

- 任务新建、编辑、删除、完成/恢复
- 关键字搜索、状态筛选、优先级筛选
- 表格、详情面板、状态饼图、优先级柱状图
- JSON 本地持久化，损坏文件自动备份
- 亮色/暗色主题，重启后保持
- 中英文资源包
- CSV 导出（后台线程）
- JUnit 5 单元测试
- JPMS 模块化、jlink 运行时镜像、jpackage 安装包

## 环境

- JDK 21（项目默认 `release=21`；JavaFX 21 本身最低 JDK 17，改用 17 时需调整 `maven.compiler.release`）
- Maven 3.9+
- JavaFX 21.0.13（由 Maven 自动下载）

## 构建与运行

```bash
mvn clean verify       # 编译 + 测试
mvn javafx:run         # 开发运行
mvn javafx:jlink       # 生成 target/taskflow 运行时镜像
```

## 打包

```bash
jpackage --type app-image --name TaskFlow --app-version 1.0.0 \
  --vendor "Example" \
  --module com.example.taskflow/com.example.taskflow.TaskFlowApp \
  --runtime-image target/taskflow \
  --dest target/dist
```

运行路径按平台不同：Linux 是 `target/dist/TaskFlow/bin/TaskFlow`，Windows 是 `target\dist\TaskFlow\TaskFlow.exe`，macOS 是 `open target/dist/TaskFlow.app`。

## 数据位置

| 系统 | 路径 |
|---|---|
| Windows | `%APPDATA%\TaskFlow\tasks.json` |
| macOS | `~/Library/Application Support/TaskFlow/tasks.json` |
| Linux | `$XDG_DATA_HOME/taskflow/tasks.json`，默认 `~/.local/share/taskflow/tasks.json` |

## 结构

```
src/main/java/com/example/taskflow
├── domain          # Task、Priority、TaskStatus、TaskRepository
├── application     # TaskService、TaskDraft、ExportService、校验
├── infrastructure  # JsonTaskRepository、AppPaths、AppSettings
└── ui              # Controller、TaskRow、FXML 加载、主题
```

依赖方向：UI → Application → Domain ← Infrastructure。

## 说明

- 这是教学项目，单用户、单进程；没有多实例文件锁。
- JSON 为全量读写，数据量大时建议替换为 SQLite 实现。
- 示例代码使用 MIT 许可证（见 `LICENSE`）；JavaFX、Jackson 等第三方依赖遵循各自许可证。
