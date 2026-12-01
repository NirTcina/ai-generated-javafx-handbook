package com.example.taskflow.application;

import com.example.taskflow.domain.model.Task;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/**
 * 导出服务：把任务写成 CSV。
 *
 * <p>导出逻辑放在应用层而不是 Controller，原因有三点：
 * 可以被测试、可以被定时任务复用、不会把文件 I/O 混进界面事件处理。</p>
 */
public final class ExportService {

    /**
     * 写入 UTF-8 BOM，方便 Windows 版 Excel 正确识别中文。
     * 其他平台读取时 BOM 会被当作普通字符，通常需要忽略，因此这里
     * 只在“面向 Excel”的导出中使用。
     */
    private static final String UTF8_BOM = "\uFEFF";

    public void exportCsv(List<Task> tasks, Path file) throws IOException {
        StringBuilder csv = new StringBuilder(UTF8_BOM);
        csv.append("id,title,description,priority,status,dueDate,tags,")
                .append("createdAt,updatedAt\n");
        for (Task task : tasks) {
            csv.append(escape(task.id())).append(',')
                    .append(escape(task.title())).append(',')
                    .append(escape(task.description())).append(',')
                    .append(escape(task.priority().name())).append(',')
                    .append(escape(task.status().name())).append(',')
                    .append(escape(task.dueDate() == null ? "" : task.dueDate().toString())).append(',')
                    .append(escape(String.join("|", task.tags()))).append(',')
                    .append(escape(task.createdAt().toString())).append(',')
                    .append(escape(task.updatedAt().toString())).append('\n');
        }
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        Files.writeString(file, csv.toString(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    /** RFC 4180：字段里有逗号、引号或换行时，用双引号包裹并转义内部引号。 */
    private static String escape(String value) {
        if (value == null) {
            return "";
        }
        boolean needQuotes = value.indexOf(',') >= 0
                || value.indexOf('"') >= 0
                || value.indexOf('\n') >= 0
                || value.indexOf('\r') >= 0;
        if (!needQuotes) {
            return value;
        }
        return '"' + value.replace("\"", "\"\"") + '"';
    }
}
