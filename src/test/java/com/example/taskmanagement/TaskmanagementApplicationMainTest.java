package com.example.taskmanagement;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.mockito.MockedStatic;

import static org.mockito.Mockito.mockStatic;

class TaskmanagementApplicationMainTest {

    @Test
    void shouldExecuteMainMethod_whenApplicationStarts() {

        try (MockedStatic<SpringApplication> mocked =
                     mockStatic(SpringApplication.class)) {

            mocked.when(() -> SpringApplication.run(
                    TaskmanagementApplication.class,
                    new String[0]
            )).thenReturn(null);

            TaskmanagementApplication.main(new String[0]);

            mocked.verify(() -> SpringApplication.run(
                    TaskmanagementApplication.class,
                    new String[0]
            ));
        }
    }
}