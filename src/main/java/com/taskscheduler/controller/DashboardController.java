package com.taskscheduler.controller;

import com.taskscheduler.model.Task;
import com.taskscheduler.service.AnalyticsService;
import com.taskscheduler.service.TaskService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.util.ResourceBundle;

@Component
public class DashboardController implements Initializable {

    @FXML private Label totalTasksLabel;
    @FXML private Label completedTasksLabel;
    @FXML private Label pendingTasksLabel;
    @FXML private Label completionRateLabel;
    @FXML private TableView<Task> taskTable;
    @FXML private TableColumn<Task, String> titleColumn;
    @FXML private TableColumn<Task, Integer> priorityColumn;
    @FXML private TableColumn<Task, String> statusColumn;
    @FXML private TableColumn<Task, String> deadlineColumn;
    @FXML private TableColumn<Task, Void> actionColumn;
    @FXML private Label nextTaskLabel;
    @FXML private Label nextTaskPriorityLabel;

    private final TaskService taskService;
    private final AnalyticsService analyticsService;

    public DashboardController(TaskService taskService, AnalyticsService analyticsService) {
        this.taskService = taskService;
        this.analyticsService = analyticsService;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupTable();
        refreshData();
    }

    private void setupTable() {
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        priorityColumn.setCellValueFactory(new PropertyValueFactory<>("priority"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        deadlineColumn.setCellValueFactory(new PropertyValueFactory<>("deadline"));

        addActionButtons();
    }

    private void addActionButtons() {
        actionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button completeBtn = new Button("Complete");
            private final Button deleteBtn = new Button("Delete");

            {
                completeBtn.setOnAction(event -> {
                    Task task = getTableView().getItems().get(getIndex());
                    taskService.updateTaskStatus(task.getId(), Task.TaskStatus.COMPLETED);
                    refreshData();
                });

                deleteBtn.setOnAction(event -> {
                    Task task = getTableView().getItems().get(getIndex());
                    taskService.deleteTask(task.getId());
                    refreshData();
                });

                completeBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 11px;");
                deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 11px;");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox box = new HBox(5, completeBtn, deleteBtn);
                    setGraphic(box);
                }
            }
        });
    }

    public void refreshData() {
        totalTasksLabel.setText(String.valueOf(analyticsService.getTotalTasks()));
        completedTasksLabel.setText(String.valueOf(analyticsService.getCompletedTasks()));
        pendingTasksLabel.setText(String.valueOf(analyticsService.getPendingTasks()));
        completionRateLabel.setText(String.format("%.1f%%", analyticsService.getCompletionRate()));

        taskTable.setItems(FXCollections.observableArrayList(taskService.getAllTasks()));

        Task nextTask = taskService.getNextTask();
        if (nextTask != null) {
            nextTaskLabel.setText(nextTask.getTitle());
            nextTaskPriorityLabel.setText("Priority: " + nextTask.getPriority());
        } else {
            nextTaskLabel.setText("No tasks available");
            nextTaskPriorityLabel.setText("");
        }
    }
}
