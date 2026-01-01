package com.taskscheduler.config;

import javafx.fxml.FXMLLoader;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;

@Component
public class SpringFXMLLoader {

    private final ApplicationContext context;

    public SpringFXMLLoader(ApplicationContext context) {
        this.context = context;
        System.out.println("SpringFXMLLoader initialized with context: " + context);
    }

    public <T> T load(String fxmlPath) throws IOException {
        System.out.println("Loading FXML from path: " + fxmlPath);

        // Try to get the resource
        InputStream fxmlStream = getClass().getResourceAsStream(fxmlPath);

        if (fxmlStream == null) {
            System.err.println("ERROR: Cannot find FXML file at: " + fxmlPath);
            System.err.println("Trying alternative path without leading slash...");

            // Try without leading slash
            fxmlStream = getClass().getResourceAsStream(fxmlPath.substring(1));

            if (fxmlStream == null) {
                throw new IOException("Cannot load FXML file: " + fxmlPath +
                        "\nMake sure the file exists in src/main/resources" + fxmlPath);
            }
        }

        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setControllerFactory(context::getBean);

            T view = loader.load(fxmlStream);
            System.out.println("Successfully loaded FXML view");

            return view;
        } finally {
            fxmlStream.close();
        }
    }
}
