package com.taskscheduler.service;

import com.taskscheduler.model.Task;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {

    private final TaskService taskService;

    public AnalyticsService(TaskService taskService) {
        this.taskService = taskService;
    }

    public long getTotalTasks() {
        return taskService.getAllTasks().size();
    }

    public long getCompletedTasks() {
        return taskService.getTasksByStatus(Task.TaskStatus.COMPLETED).size();
    }

    public long getPendingTasks() {
        return taskService.getTasksByStatus(Task.TaskStatus.PENDING).size();
    }

    public double getCompletionRate() {
        long total = getTotalTasks();
        if (total == 0) return 0.0;
        return (getCompletedTasks() * 100.0) / total;
    }

    public Map<Integer, Long> getTasksByPriority() {
        return taskService.getAllTasks().stream()
                .collect(Collectors.groupingBy(Task::getPriority, Collectors.counting()));
    }

    public double getAverageCompletionTime() {
        List<Task> completedTasks = taskService.getTasksByStatus(Task.TaskStatus.COMPLETED);
        if (completedTasks.isEmpty()) return 0.0;

        double totalMinutes = completedTasks.stream()
                .filter(task -> task.getCompletedAt() != null)
                .mapToDouble(task -> Duration.between(task.getCreatedAt(),
                        task.getCompletedAt()).toMinutes())
                .sum();

        return totalMinutes / completedTasks.size();
    }

    public List<Task> getOverdueTasks() {
        LocalDateTime now = LocalDateTime.now();
        return taskService.getAllTasks().stream()
                .filter(task -> task.getDeadline() != null &&
                        task.getDeadline().isBefore(now) &&
                        task.getStatus() != Task.TaskStatus.COMPLETED)
                .collect(Collectors.toList());
    }

    public int getTotalEstimatedTime() {
        return taskService.getTasksByStatus(Task.TaskStatus.PENDING).stream()
                .mapToInt(Task::getEstimatedDuration)
                .sum();
    }
}
