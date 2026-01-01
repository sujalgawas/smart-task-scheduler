package com.taskscheduler.controller;

import com.taskscheduler.model.Task;
import com.taskscheduler.service.AnalyticsService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.*;
import javafx.scene.control.Label;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.util.Map;
import java.util.ResourceBundle;

@Component
public class AnalyticsController implements Initializable {

    @FXML private Label totalTasksLabel;
    @FXML private Label completedTasksLabel;
    @FXML private Label pendingTasksLabel;
    @FXML private Label completionRateLabel;
    @FXML private Label overdueTasksLabel;
    @FXML private Label avgCompletionLabel;
    @FXML private Label totalEstimatedLabel;
    @FXML private BarChart<String, Number> priorityChart;
    @FXML private PieChart statusPieChart;

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        refreshAnalytics();
    }

    @FXML
    public void refreshAnalytics() {
        updateStatistics();
        updateCharts();
    }

    private void updateStatistics() {
        totalTasksLabel.setText(String.valueOf(analyticsService.getTotalTasks()));
        completedTasksLabel.setText(String.valueOf(analyticsService.getCompletedTasks()));
        pendingTasksLabel.setText(String.valueOf(analyticsService.getPendingTasks()));
        completionRateLabel.setText(String.format("%.1f%%", analyticsService.getCompletionRate()));
        overdueTasksLabel.setText(String.valueOf(analyticsService.getOverdueTasks().size()));
        avgCompletionLabel.setText(String.format("%.1f mins", analyticsService.getAverageCompletionTime()));
        totalEstimatedLabel.setText(analyticsService.getTotalEstimatedTime() + " mins");
    }

    private void updateCharts() {
        priorityChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Tasks");

        Map<Integer, Long> priorityData = analyticsService.getTasksByPriority();
        for (int i = 1; i <= 5; i++) {
            series.getData().add(new XYChart.Data<>("Priority " + i,
                    priorityData.getOrDefault(i, 0L)));
        }
        priorityChart.getData().add(series);

        statusPieChart.getData().clear();
        statusPieChart.getData().add(new PieChart.Data("Completed",
                analyticsService.getCompletedTasks()));
        statusPieChart.getData().add(new PieChart.Data("Pending",
                analyticsService.getPendingTasks()));
        statusPieChart.getData().add(new PieChart.Data("Overdue",
                analyticsService.getOverdueTasks().size()));
    }
}
