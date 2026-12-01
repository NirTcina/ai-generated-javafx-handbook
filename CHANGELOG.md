# Changelog

**该 Changelog 由 AI 完成。**
本文件记录所有值得注意的变更。

格式参考 [Keep a Changelog 1.1.0](https://keepachangelog.com/en/1.1.0/)，
版本号遵循 [Semantic Versioning 2.0.0](https://semver.org/spec/v2.0.0.html)。

## [Unreleased]

## [1.2.0] - 2026-12-01

这是一次针对 JPMS、jlink/jpackage 与平台边界的复审版本。

### Added

- 在 17.10、18.4 明确说明：`jlink` 只能链接显式模块；自动模块可以参与编译和运行，但不能进入运行时镜像。
- 补充 JavaFX 21.0.13 的 Maven 平台构件矩阵：可用 `linux`、`linux-aarch64`、`mac`、`mac-aarch64`、`win`（x86_64）；Windows AArch64 没有对应构件。
- 补充限定导出写法 `exports ... to javafx.graphics;`，并说明它与无条件 `exports` 的取舍。
- 在 17.10、18.4 增加 jlink 压缩参数的版本说明：JDK 21.0.13 支持 `zip-0`～`zip-9`，数值 `0/1/2` 已弃用；更早的 21.0.x 以 `jlink --help` 为准。
- 补充说明 `javafx-maven-plugin 0.0.8` 的 `<compress>2</compress>` 是插件参数，等价于 `zip-6`，JDK 21.0.13 会打印弃用警告但不影响结果。
- 补充说明 TaskFlow 使用的 Jackson 2.17 jar 带多版本 `module-info`，属于显式模块，可以被 jlink 链接。

### Changed

- 将异常排查建议从“看第一个 `Caused by`”统一改为“沿 `Caused by` 链找到最深层原因”。
- 更新封面、前言与版本说明为 v1.2（复审版）。
- 更新 18.3 的插件配置注释，解释压缩参数的来源与警告。
- 统一 Windows app-image 与 jlink 启动脚本的表述：jlink 生成 `.bat`，`.exe` 由 jpackage 生成。

### Fixed

- 修正“jlink 可以链接自动模块”的错误表述。
- 修正“JavaFX 21.0.13 在 Windows/Linux 上支持任意 x86_64/aarch64 组合”的过度概括。
- 修正压缩参数的绝对化表述，明确 JDK 21.0.13 与早期 21.0.x 的行为差异。
- 修正 `jpackage` 安装包路径只按 Linux 描述的问题，补充 Windows 与 macOS 的产物结构。
- 修正 jlink 手工命令未包含 Jackson 依赖、可能导致模块解析失败的问题。
- 修正“签名不属于 jpackage 参数”的绝对说法：Windows 使用 `signtool`，macOS 可使用 `--mac-sign` 或 `codesign` + `notarytool`。

> 验证：`mvn clean verify` 通过（14 个测试）；jlink 与 jpackage app-image 已实测；DOCX 为 217 页，440 个书签，542 个内部链接，失效锚点为 0。

## [1.1.0] - 2026-12-01

首个公开发布版本。

### Added

- 完整教程正文：21 章，覆盖环境、生命周期、布局、控件、事件、绑定、CSS、FXML、动画、图表、媒体、WebView、并发、持久化、分层架构、测试、模块化、打包与完整实战。
- 6 个附录：源码清单、API 索引、jpackage 参数、异常速查、术语表与参考资料。
- TaskFlow 配套项目：分层架构、JSON 持久化、主题切换、CSV 导出、JUnit 5 测试、jlink/jpackage 配置。
- 可点击的快速索引、章首导航与 Word 书签；DOCX 支持按标题浏览。

### Changed

- 按 runoob 教学体例重排章节，采用“需求 → API → 代码 → 解释 → 练习”的讲解顺序。
- 对全书做了一轮语言修饰，减少模板化过渡、重复对比和口号式收尾。

### Fixed

- 修正 JavaFX 21 的最低 JDK 版本、`Application.init()` 线程归属、默认/取消按钮行为等基础表述。
- 修正 JavaFX CSS 字体族列表、`:empty` 伪类适用范围、CSS 尺寸属性等样式问题。
- 修正 `DateAxis`、`WebHistory.goBack()`、`Worker` 类型、JS 桥接对象生命周期、`AudioClip` 现状等 API 表述。
- 修正 TestFX `%` 选择器、附录 API 名称、`requires static` 定义与 JLS/JVMS 链接。
- 使 TaskFlow 文档与源码一致：导出能力、排序方向、首次写入文件、部分国际化、平台产物路径等。
