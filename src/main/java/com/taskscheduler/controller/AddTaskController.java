package com.taskscheduler.controller;

import com.taskscheduler.model.Task;
import com.taskscheduler.service.TaskService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import org.springframework.stereotype.Component;

import java.net.URL;
import java.time.LocalDateTime;
import java.util.ResourceBundle;
import java.util.UUID;

@Component
public class AddTaskController implements Initializable {

    @FXML private TextField titleField;
    @FXML private TextArea descriptionArea;
    @FXML private ComboBox<Integer> priorityComboBox;
    @FXML private DatePicker deadlinePicker;
    @FXML private TextField durationField;
    @FXML private TextField tagsField;
    @FXML private ComboBox<String> dependencyComboBox;

    private final TaskService taskService;

    public AddTaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Populate priority ComboBox with Integer values
        priorityComboBox.setItems(FXCollections.observableArrayList(1, 2, 3, 4, 5));
        priorityComboBox.setValue(3); // Set default value

        loadDependencies();
    }

    private void loadDependencies() {
        dependencyComboBox.getItems().clear();
        taskService.getAllTasks().forEach(task ->
                dependencyComboBox.getItems().add(task.getId() + " - " + task.getTitle()));
    }

    @FXML
    public void saveTask() {
        try {
            // Validate inputs
            if (titleField.getText() == null || titleField.getText().trim().isEmpty()) {
                showAlert("Validation Error", "Please enter a task title", Alert.AlertType.WARNING);
                return;
            }

            if (priorityComboBox.getValue() == null) {
                showAlert("Validation Error", "Please select a priority", Alert.AlertType.WARNING);
                return;
            }

            if (durationField.getText() == null || durationField.getText().trim().isEmpty()) {
                showAlert("Validation Error", "Please enter duration in minutes", Alert.AlertType.WARNING);
                return;
            }

            String id = UUID.randomUUID().toString();
            String title = titleField.getText().trim();
            String description = descriptionArea.getText();
            int priority = priorityComboBox.getValue();
            LocalDateTime deadline = deadlinePicker.getValue() != null ?
                    deadlinePicker.getValue().atStartOfDay() : null;
            int duration = Integer.parseInt(durationField.getText().trim());

            Task task = new Task(id, title, description, priority, deadline, duration);

            // Add tags if provided
            if (tagsField.getText() != null && !tagsField.getText().trim().isEmpty()) {
                String[] tags = tagsField.getText().split(",");
                for (String tag : tags) {
                    task.getTags().add(tag.trim());
                }
            }

            taskService.addTask(task);

            // Add dependency if selected
            String selectedDep = dependencyComboBox.getValue();
            if (selectedDep != null && !selectedDep.isEmpty()) {
                String depId = selectedDep.split(" - ")[0];
                taskService.addDependency(id, depId);
            }

            showAlert("Success", "Task added successfully!", Alert.AlertType.INFORMATION);
            clearForm();
            loadDependencies(); // Reload dependencies to include new task

        } catch (NumberFormatException e) {
            showAlert("Error", "Duration must be a valid number", Alert.AlertType.ERROR);
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to add task: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void clearForm() {
        titleField.clear();
        descriptionArea.clear();
        priorityComboBox.setValue(3);
        deadlinePicker.setValue(null);
        durationField.clear();
        tagsField.clear();
        dependencyComboBox.setValue(null);
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
