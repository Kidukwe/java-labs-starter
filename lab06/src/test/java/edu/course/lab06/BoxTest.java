package edu.course.lab06;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoxTest {
    @Test
    void storesAndReplacesText() {
        Box<String> box = new Box<>("cat");

        assertEquals("cat", box.get());
        box.set("dog");
        assertEquals("dog", box.get());

        // box.set(42); // Не компилируется: Box<String> принимает только String.
    }

    @Test
    void storesAndReplacesInteger() {
        Box<Integer> box = new Box<>(10);

        assertEquals(10, box.get());
        box.set(20);
        assertEquals(20, box.get());
    }
}
