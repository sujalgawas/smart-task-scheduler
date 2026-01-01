package com.taskscheduler.controller;

import com.taskscheduler.model.Task;
import com.taskscheduler.service.TaskService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.util.*;

@Component
public class DependencyGraphController implements Initializable {

    @FXML private Canvas graphCanvas;

    private final TaskService taskService;
    private Map<String, Point> taskPositions;

    public DependencyGraphController(TaskService taskService) {
        this.taskService = taskService;
        this.taskPositions = new HashMap<>();
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        drawGraph();
    }

    @FXML
    public void refreshGraph() {
        drawGraph();
    }

    @FXML
    public void autoLayout() {
        drawGraph();
    }

    private void drawGraph() {
        GraphicsContext gc = graphCanvas.getGraphicsContext2D();
        gc.clearRect(0, 0, graphCanvas.getWidth(), graphCanvas.getHeight());

        List<Task> tasks = taskService.getAllTasks();
        if (tasks.isEmpty()) {
            gc.setFill(Color.GRAY);
            gc.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
            gc.fillText("No tasks to display", graphCanvas.getWidth()/2 - 70, graphCanvas.getHeight()/2);
            return;
        }

        calculateNodePositions(tasks);

        gc.setStroke(Color.GRAY);
        gc.setLineWidth(2);
        for (Task task : tasks) {
            Point fromPos = taskPositions.get(task.getId());
            for (String depId : task.getDependencies()) {
                Point toPos = taskPositions.get(depId);
                if (toPos != null) {
                    drawArrow(gc, toPos.x, toPos.y, fromPos.x, fromPos.y);
                }
            }
        }

        for (Task task : tasks) {
            Point pos = taskPositions.get(task.getId());
            drawTaskNode(gc, task, pos.x, pos.y);
        }
    }

    private void calculateNodePositions(List<Task> tasks) {
        List<Task> sortedTasks = taskService.getSuggestedTaskOrder();
        Map<String, Integer> levels = new HashMap<>();

        for (Task task : sortedTasks) {
            int maxDepLevel = -1;
            for (String depId : task.getDependencies()) {
                if (levels.containsKey(depId)) {
                    maxDepLevel = Math.max(maxDepLevel, levels.get(depId));
                }
            }
            levels.put(task.getId(), maxDepLevel + 1);
        }

        Map<Integer, List<Task>> tasksByLevel = new HashMap<>();
        for (Task task : tasks) {
            int level = levels.getOrDefault(task.getId(), 0);
            tasksByLevel.computeIfAbsent(level, k -> new ArrayList<>()).add(task);
        }

        int levelWidth = 250;
        int nodeHeight = 80;
        int startX = 100;
        int startY = 50;

        for (Map.Entry<Integer, List<Task>> entry : tasksByLevel.entrySet()) {
            int level = entry.getKey();
            List<Task> levelTasks = entry.getValue();

            int x = startX + (level * levelWidth);
            for (int i = 0; i < levelTasks.size(); i++) {
                Task task = levelTasks.get(i);
                int y = startY + (i * nodeHeight) + (i * 30);
                taskPositions.put(task.getId(), new Point(x, y));
            }
        }
    }

    private void drawTaskNode(GraphicsContext gc, Task task, double x, double y) {
        double width = 180;
        double height = 60;

        Color nodeColor = getColorByPriority(task.getPriority());
        gc.setFill(nodeColor);
        gc.fillRoundRect(x - width/2, y - height/2, width, height, 10, 10);

        gc.setStroke(Color.BLACK);
        gc.setLineWidth(2);
        gc.strokeRoundRect(x - width/2, y - height/2, width, height, 10, 10);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        String displayText = task.getTitle().length() > 20 ?
                task.getTitle().substring(0, 17) + "..." : task.getTitle();
        gc.fillText(displayText, x - width/2 + 10, y - 10);

        gc.setFont(Font.font("Arial", FontWeight.NORMAL, 10));
        gc.fillText("Priority: " + task.getPriority(), x - width/2 + 10, y + 10);
        gc.fillText("Status: " + task.getStatus(), x - width/2 + 10, y + 25);
    }

    private void drawArrow(GraphicsContext gc, double x1, double y1, double x2, double y2) {
        gc.strokeLine(x1, y1, x2, y2);

        double angle = Math.atan2(y2 - y1, x2 - x1);
        double arrowLength = 10;
        double arrowAngle = Math.PI / 6;

        double x3 = x2 - arrowLength * Math.cos(angle - arrowAngle);
        double y3 = y2 - arrowLength * Math.sin(angle - arrowAngle);
        double x4 = x2 - arrowLength * Math.cos(angle + arrowAngle);
        double y4 = y2 - arrowLength * Math.sin(angle + arrowAngle);

        gc.strokeLine(x2, y2, x3, y3);
        gc.strokeLine(x2, y2, x4, y4);
    }

    private Color getColorByPriority(int priority) {
        return switch (priority) {
            case 1 -> Color.web("#e74c3c");
            case 2 -> Color.web("#e67e22");
            case 3 -> Color.web("#f39c12");
            case 4 -> Color.web("#3498db");
            case 5 -> Color.web("#95a5a6");
            default -> Color.web("#34495e");
        };
    }

    private static class Point {
        double x, y;
        Point(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }
}
