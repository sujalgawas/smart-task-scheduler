package com.taskscheduler.smart_task_scheduler;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class SmartTaskSchedulerApplicationTests {

	@Test
    private void testFxmlLoad() {
        try {
            System.out.println("Testing FXML load...");
            var resource = getClass().getResource("/fxml/add-task.fxml");
            System.out.println("Resource found: " + resource);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


}
