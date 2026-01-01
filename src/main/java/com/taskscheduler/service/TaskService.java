package com.taskscheduler.service;

import com.taskscheduler.model.Task;
import com.taskscheduler.model.TaskGraph;
import org.springframework.stereotype.Service;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TaskService {

    private final TaskGraph taskGraph;
    private final PriorityQueue<Task> taskQueue;

    public TaskService() {
        this.taskGraph = new TaskGraph();
        this.taskQueue = new PriorityQueue<>();
    }

    public void addTask(Task task) {
        taskGraph.addTask(task);
        taskQueue.offer(task);
    }

    public void addDependency(String taskId, String dependsOnTaskId) {
        taskGraph.addDependency(taskId, dependsOnTaskId);
    }

    public Task getNextTask() {
        // Get tasks that can be executed (dependencies met)
        List<Task> executableTasks = taskQueue.stream()
                .filter(task -> task.getStatus() == Task.TaskStatus.PENDING)
                .filter(task -> taskGraph.canExecuteTask(task.getId()))
                .collect(Collectors.toList());

        return executableTasks.isEmpty() ? null : executableTasks.get(0);
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(taskGraph.getTasks().values());
    }

    public List<Task> getTasksByStatus(Task.TaskStatus status) {
        return taskGraph.getTasks().values().stream()
                .filter(task -> task.getStatus() == status)
                .sorted()
                .collect(Collectors.toList());
    }

    public List<Task> getSuggestedTaskOrder() {
        return taskGraph.getTopologicalOrder();
    }

    public void updateTaskStatus(String taskId, Task.TaskStatus status) {
        Task task = taskGraph.getTasks().get(taskId);
        if (task != null) {
            task.setStatus(status);
            if (status == Task.TaskStatus.COMPLETED) {
                task.setCompletedAt(java.time.LocalDateTime.now());
            }
        }
    }

    public void deleteTask(String taskId) {
        taskGraph.getTasks().remove(taskId);
        taskQueue.removeIf(task -> task.getId().equals(taskId));
    }

    public TaskGraph getTaskGraph() {
        return taskGraph;
    }

    public Task getTaskById(String taskId) {
        return taskGraph.getTasks().get(taskId);
    }
}
