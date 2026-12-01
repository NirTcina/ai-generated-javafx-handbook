package com.example.taskflow.infrastructure.persistence;

/**
 * 数据访问失败。把受检的 IOException 包装成运行时异常，
 * 让应用层不必到处写 try/catch，同时在最外层统一提示用户。
 */
public final class RepositoryException extends RuntimeException {

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
