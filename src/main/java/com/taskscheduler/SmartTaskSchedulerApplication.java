package com.taskscheduler;

import com.taskscheduler.config.SpringFXMLLoader;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class SmartTaskSchedulerApplication extends Application {

    private ConfigurableApplicationContext springContext;
    private BorderPane rootLayout;
    private SpringFXMLLoader fxmlLoader;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void init() {
        System.out.println("Initializing Spring Context...");
        springContext = SpringApplication.run(SmartTaskSchedulerApplication.class);
        fxmlLoader = springContext.getBean(SpringFXMLLoader.class);
        System.out.println("Spring Context Initialized!");
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            primaryStage.setTitle("Smart Task Scheduler");

            rootLayout = new BorderPane();
            MenuBar menuBar = createMenuBar();
            rootLayout.setTop(menuBar);

            // Load Dashboard by default
            loadView("/fxml/dashboard.fxml");

            Scene scene = new Scene(rootLayout, 1200, 800);
            primaryStage.setScene(scene);
            primaryStage.show();

            System.out.println("Application started successfully!");
        } catch (Exception e) {
            e.printStackTrace();
            showError("Startup Error", "Failed to start application: " + e.getMessage());
        }
    }

    private MenuBar createMenuBar() {
        MenuBar menuBar = new MenuBar();
        Menu viewMenu = new Menu("View");

        MenuItem dashboardItem = new MenuItem("Dashboard");
        MenuItem addTaskItem = new MenuItem("Add Task");
        MenuItem dependencyItem = new MenuItem("Dependency Graph");
        MenuItem focusItem = new MenuItem("Focus Mode");
        MenuItem analyticsItem = new MenuItem("Analytics");

        dashboardItem.setOnAction(e -> {
            System.out.println("Loading Dashboard...");
            loadView("/fxml/dashboard.fxml");
        });

        addTaskItem.setOnAction(e -> {
            System.out.println("Loading Add Task...");
            loadView("/fxml/add-task.fxml");
        });

        dependencyItem.setOnAction(e -> {
            System.out.println("Loading Dependency Graph...");
            loadView("/fxml/dependency-graph.fxml");
        });

        focusItem.setOnAction(e -> {
            System.out.println("Loading Focus Mode...");
            loadView("/fxml/focus-mode.fxml");
        });

        analyticsItem.setOnAction(e -> {
            System.out.println("Loading Analytics...");
            loadView("/fxml/analytics.fxml");
        });

        viewMenu.getItems().addAll(dashboardItem, addTaskItem, dependencyItem,
                focusItem, analyticsItem);
        menuBar.getMenus().add(viewMenu);

        return menuBar;
    }

    private void loadView(String fxmlPath) {
        try {
            System.out.println("Attempting to load FXML: " + fxmlPath);

            Parent view = fxmlLoader.load(fxmlPath);

            if (view == null) {
                System.err.println("ERROR: Loaded view is null!");
                showError("Load Error", "Failed to load view from: " + fxmlPath);
                return;
            }

            rootLayout.setCenter(view);
            System.out.println("Successfully loaded: " + fxmlPath);

        } catch (Exception e) {
            System.err.println("ERROR loading FXML: " + fxmlPath);
            e.printStackTrace();
            showError("Load Error", "Failed to load view: " + fxmlPath + "\n\nError: " + e.getMessage());
        }
    }

    private void showError(String title, String content) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }

    @Override
    public void stop() {
        System.out.println("Shutting down...");
        springContext.close();
        Platform.exit();
    }
}
