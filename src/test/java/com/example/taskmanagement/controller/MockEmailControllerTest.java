package com.example.taskmanagement.controller;

import com.example.taskmanagement.service.MockEmailProvider;
import org.junit.jupiter.api.Test;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MockEmailControllerTest {
    @Test void sendsEmailUsingHeaderKeyAndBodyFields() {
        MockEmailProvider provider=mock(MockEmailProvider.class);
        var response=new MockEmailController(provider).send("job-1",Map.of("to","a@b.test","subject","Hi"));
        assertEquals(200,response.getStatusCode().value());assertEquals("sent",response.getBody().get("status"));
        verify(provider).send("job-1","a@b.test","Hi");
    }
    @Test void defaultsMissingEmailFieldsToEmptyText() {
        MockEmailProvider provider=mock(MockEmailProvider.class);
        new MockEmailController(provider).send("job-2",Map.of());verify(provider).send("job-2","","");
    }
}
