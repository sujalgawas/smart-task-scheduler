package com.taskscheduler.model;

import lombok.Data;
import java.util.*;

@Data
public class TaskGraph {
    private Map<String, Task> tasks;
    private Map<String, List<String>> adjacencyList; // taskId -> list of dependent task IDs
    private Map<String, Integer> inDegree; // For topological sorting

    public TaskGraph() {
        this.tasks = new HashMap<>();
        this.adjacencyList = new HashMap<>();
        this.inDegree = new HashMap<>();
    }

    public void addTask(Task task) {
        tasks.put(task.getId(), task);
        adjacencyList.putIfAbsent(task.getId(), new ArrayList<>());
        inDegree.putIfAbsent(task.getId(), 0);
    }

    public void addDependency(String taskId, String dependsOnTaskId) {
        if (!tasks.containsKey(taskId) || !tasks.containsKey(dependsOnTaskId)) {
            throw new IllegalArgumentException("Both tasks must exist in the graph");
        }

        // Check for circular dependency
        if (hasCyclicDependency(dependsOnTaskId, taskId)) {
            throw new IllegalArgumentException("Adding this dependency would create a cycle");
        }

        adjacencyList.get(dependsOnTaskId).add(taskId);
        tasks.get(taskId).getDependencies().add(dependsOnTaskId);
        inDegree.put(taskId, inDegree.get(taskId) + 1);
    }

    private boolean hasCyclicDependency(String start, String target) {
        Set<String> visited = new HashSet<>();
        Queue<String> queue = new LinkedList<>();
        queue.offer(start);

        while (!queue.isEmpty()) {
            String current = queue.poll();
            if (current.equals(target)) {
                return true;
            }
            if (visited.contains(current)) {
                continue;
            }
            visited.add(current);
            queue.addAll(adjacencyList.getOrDefault(current, Collections.emptyList()));
        }
        return false;
    }

    public List<Task> getTopologicalOrder() {
        List<Task> result = new ArrayList<>();
        Map<String, Integer> tempInDegree = new HashMap<>(inDegree);
        PriorityQueue<Task> queue = new PriorityQueue<>();

        // Add all tasks with no dependencies
        for (String taskId : tasks.keySet()) {
            if (tempInDegree.get(taskId) == 0) {
                queue.offer(tasks.get(taskId));
            }
        }

        while (!queue.isEmpty()) {
            Task current = queue.poll();
            result.add(current);

            // Reduce in-degree for dependent tasks
            for (String dependentId : adjacencyList.get(current.getId())) {
                tempInDegree.put(dependentId, tempInDegree.get(dependentId) - 1);
                if (tempInDegree.get(dependentId) == 0) {
                    queue.offer(tasks.get(dependentId));
                }
            }
        }

        return result;
    }

    public List<String> getDependentTasks(String taskId) {
        return adjacencyList.getOrDefault(taskId, Collections.emptyList());
    }

    public boolean canExecuteTask(String taskId) {
        Task task = tasks.get(taskId);
        if (task == null) return false;

        for (String depId : task.getDependencies()) {
            Task depTask = tasks.get(depId);
            if (depTask.getStatus() != Task.TaskStatus.COMPLETED) {
                return false;
            }
        }
        return true;
    }
}
