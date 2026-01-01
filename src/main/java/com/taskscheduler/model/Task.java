package com.taskscheduler.model;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
public class Task implements Comparable<Task> {
    private String id;
    private String title;
    private String description;
    private int priority; // Lower value = higher priority (1-5)
    private LocalDateTime deadline;
    private LocalDateTime createdAt;
    private LocalDateTime completedAt;
    private TaskStatus status;
    private int estimatedDuration; // in minutes
    private Set<String> dependencies; // Task IDs this task depends on
    private Set<String> tags;

    public Task(String id, String title, String description, int priority,
                LocalDateTime deadline, int estimatedDuration) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.priority = priority;
        this.deadline = deadline;
        this.estimatedDuration = estimatedDuration;
        this.createdAt = LocalDateTime.now();
        this.status = TaskStatus.PENDING;
        this.dependencies = new HashSet<>();
        this.tags = new HashSet<>();
    }

    @Override
    public int compareTo(Task other) {
        // First compare by priority
        int priorityComparison = Integer.compare(this.priority, other.priority);
        if (priorityComparison != 0) {
            return priorityComparison;
        }
        // If priority is same, compare by deadline
        if (this.deadline != null && other.deadline != null) {
            return this.deadline.compareTo(other.deadline);
        }
        return 0;
    }

    public enum TaskStatus {
        PENDING, IN_PROGRESS, COMPLETED, BLOCKED
    }
}
