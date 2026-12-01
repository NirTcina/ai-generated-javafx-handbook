package com.example.taskflow.domain.repository;

import com.example.taskflow.domain.model.Task;

import java.util.List;
import java.util.Optional;

/**
 * 任务仓储接口（Repository Pattern）。
 *
 * <p>领域层只关心“能存、能取”，不关心数据究竟放在 JSON、SQLite 还是远程服务器。
 * 基础设施层负责提供实现，这样业务逻辑可以在测试中替换成内存实现。</p>
 */
public interface TaskRepository {

    /** 返回全部任务；没有数据时返回空列表，而不是 null。 */
    List<Task> findAll();

    /** 按 id 查找。 */
    Optional<Task> findById(String id);

    /** 新增或更新一个任务（upsert）。 */
    void save(Task task);

    /** 按 id 删除；id 不存在时静默返回。 */
    void deleteById(String id);
}
