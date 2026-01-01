package com.taskscheduler.controller;

import com.taskscheduler.model.Task;
import com.taskscheduler.service.TaskService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.util.Duration;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.util.ResourceBundle;

@Component
public class FocusModeController implements Initializable {

    @FXML private Label taskLabel;
    @FXML private Label timerLabel;
    @FXML private Label priorityLabel;
    @FXML private Label estimatedTimeLabel;
    @FXML private ProgressBar progressBar;
    @FXML private Label tasksCompletedTodayLabel;
    @FXML private Label totalFocusTimeLabel;

    private final TaskService taskService;
    private Timeline timeline;
    private int timeRemaining;
    private Task currentTask;
    private int tasksCompletedToday = 0;
    private int totalFocusTime = 0;

    public FocusModeController(TaskService taskService) {
        this.taskService = taskService;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        updateStatistics();
    }

    @FXML
    public void loadNextTask() {
        currentTask = taskService.getNextTask();
        if (currentTask != null) {
            taskLabel.setText(currentTask.getTitle());
            priorityLabel.setText("Priority: " + currentTask.getPriority());
            estimatedTimeLabel.setText("Estimated: " + currentTask.getEstimatedDuration() + " mins");
            timeRemaining = currentTask.getEstimatedDuration() * 60;
            updateTimerDisplay();
            progressBar.setProgress(0);
            taskService.updateTaskStatus(currentTask.getId(), Task.TaskStatus.IN_PROGRESS);
        } else {
            taskLabel.setText("No available tasks!");
            priorityLabel.setText("");
            estimatedTimeLabel.setText("");
        }
    }

    @FXML
    public void startTimer() {
        if (currentTask == null) {
            loadNextTask();
        }

        if (timeline != null) {
            timeline.stop();
        }

        timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (timeRemaining > 0) {
                timeRemaining--;
                totalFocusTime++;
                updateTimerDisplay();
                updateProgress();
                updateStatistics();
            } else {
                timeline.stop();
                taskLabel.setText("Time's up for: " + currentTask.getTitle());
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    @FXML
    public void pauseTimer() {
        if (timeline != null) {
            timeline.pause();
        }
    }

    @FXML
    public void resetTimer() {
        if (timeline != null) {
            timeline.stop();
        }
        if (currentTask != null) {
            timeRemaining = currentTask.getEstimatedDuration() * 60;
            updateTimerDisplay();
            progressBar.setProgress(0);
        }
    }

    @FXML
    public void completeTask() {
        if (currentTask != null) {
            taskService.updateTaskStatus(currentTask.getId(), Task.TaskStatus.COMPLETED);
            tasksCompletedToday++;
            taskLabel.setText("Task completed! Load next task.");
            priorityLabel.setText("");
            estimatedTimeLabel.setText("");
            if (timeline != null) {
                timeline.stop();
            }
            timerLabel.setText("00:00");
            progressBar.setProgress(1.0);
            currentTask = null;
            updateStatistics();
        }
    }

    private void updateTimerDisplay() {
        int minutes = timeRemaining / 60;
        int seconds = timeRemaining % 60;
        timerLabel.setText(String.format("%02d:%02d", minutes, seconds));
    }

    private void updateProgress() {
        if (currentTask != null) {
            int totalTime = currentTask.getEstimatedDuration() * 60;
            double progress = 1.0 - ((double) timeRemaining / totalTime);
            progressBar.setProgress(progress);
        }
    }

    private void updateStatistics() {
        tasksCompletedTodayLabel.setText(String.valueOf(tasksCompletedToday));
        totalFocusTimeLabel.setText((totalFocusTime / 60) + " min");
    }
}
