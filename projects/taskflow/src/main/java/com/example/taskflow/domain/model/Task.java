package com.example.taskflow.domain.model;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 任务领域模型。
 *
 * <p>这是一个不可变对象（immutable object）：所有字段都是 final 的，
 * 修改任务时返回一个新对象，而不是原地修改。不可变对象更容易测试，
 * 也避免了界面与后台线程同时修改同一份数据的问题。</p>
 */
public record Task(
        String id,
        String title,
        String description,
        Priority priority,
        LocalDate dueDate,
        TaskStatus status,
        Set<String> tags,
        Instant createdAt,
        Instant updatedAt) {

    /** 标题最大长度。 */
    public static final int MAX_TITLE_LENGTH = 120;
    /** 描述最大长度。 */
    public static final int MAX_DESCRIPTION_LENGTH = 2_000;
    /** 标签最大数量。 */
    public static final int MAX_TAG_COUNT = 8;
    /** 单个标签最大长度。 */
    public static final int MAX_TAG_LENGTH = 20;

    /**
     * 紧凑构造器：在对象创建时完成规范化与校验。
     * 这样任何一层创建出来的 Task 都一定是合法的。
     */
    public Task {
        id = requireText(id, "id");
        title = requireText(title, "title");
        if (title.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("标题不能超过 " + MAX_TITLE_LENGTH + " 个字符");
        }
        description = description == null ? "" : description.strip();
        if (description.length() > MAX_DESCRIPTION_LENGTH) {
            throw new IllegalArgumentException("描述不能超过 " + MAX_DESCRIPTION_LENGTH + " 个字符");
        }
        priority = Objects.requireNonNull(priority, "priority");
        status = Objects.requireNonNull(status, "status");
        tags = normalizeTags(tags);
        createdAt = Objects.requireNonNull(createdAt, "createdAt");
        updatedAt = Objects.requireNonNull(updatedAt, "updatedAt");
    }

    /** 是否已完成。 */
    public boolean isDone() {
        return status == TaskStatus.DONE;
    }

    /** 是否已逾期（截止日期早于今天，且尚未完成）。 */
    public boolean isOverdue(LocalDate today) {
        return dueDate != null && status.isOpen() && dueDate.isBefore(today);
    }

    /** 返回一个只改变状态的新任务。 */
    public Task withStatus(TaskStatus newStatus, Instant now) {
        return new Task(id, title, description, priority, dueDate,
                Objects.requireNonNull(newStatus, "newStatus"), tags, createdAt, now);
    }

    /** 返回一个只改变可编辑字段的新任务，id、状态和创建时间保持不变。 */
    public Task withDetails(String newTitle, String newDescription, Priority newPriority,
                            LocalDate newDueDate, Set<String> newTags, Instant now) {
        return new Task(id, newTitle, newDescription, newPriority, newDueDate,
                status, newTags, createdAt, now);
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " 不能为空");
        }
        return value.strip();
    }

    private static Set<String> normalizeTags(Set<String> rawTags) {
        if (rawTags == null || rawTags.isEmpty()) {
            return Set.of();
        }
        Set<String> normalized = rawTags.stream()
                .filter(Objects::nonNull)
                .map(String::strip)
                .filter(tag -> !tag.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (normalized.size() > MAX_TAG_COUNT) {
            throw new IllegalArgumentException("标签不能超过 " + MAX_TAG_COUNT + " 个");
        }
        for (String tag : normalized) {
            if (tag.length() > MAX_TAG_LENGTH) {
                throw new IllegalArgumentException("单个标签不能超过 " + MAX_TAG_LENGTH + " 个字符");
            }
        }
        return Set.copyOf(normalized);
    }
}
