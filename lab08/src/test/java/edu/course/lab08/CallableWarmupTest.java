package edu.course.lab08;

import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CallableWarmupTest {

    @Test
    void returnsResultsInSubmissionOrder() throws Exception {
        assertEquals(List.of(10, 20, 30), CallableWarmup.run());
    }
}