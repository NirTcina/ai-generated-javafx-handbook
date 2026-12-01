package com.example.taskflow.application;

import java.util.Map;

/**
 * 输入校验失败。errors 的 key 是字段名，value 是给用户看的提示。
 */
public final class ValidationException extends RuntimeException {

    private final Map<String, String> errors;

    public ValidationException(Map<String, String> errors) {
        super("输入内容不合法");
        this.errors = Map.copyOf(errors);
    }

    public Map<String, String> errors() {
        return errors;
    }

    /** 把所有字段错误拼成一段适合显示在对话框里的文字。 */
    public String userMessage() {
        return String.join("\n", errors.values());
    }
}
