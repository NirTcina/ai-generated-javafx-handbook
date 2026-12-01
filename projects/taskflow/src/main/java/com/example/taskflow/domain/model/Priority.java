package com.example.taskflow.domain.model;

/**
 * 任务优先级。枚举的顺序就是“从低到高”，因此可以直接用于排序。
 */
public enum Priority {
    LOW(1),
    MEDIUM(2),
    HIGH(3),
    URGENT(4);

    private final int weight;

    Priority(int weight) {
        this.weight = weight;
    }

    public int weight() {
        return weight;
    }
}
