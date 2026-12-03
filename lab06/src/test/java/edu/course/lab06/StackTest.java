package edu.course.lab06;

import java.util.NoSuchElementException;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StackTest {
    @Test
    void startsEmpty() {
        Stack<String> stack = new Stack<>();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void peeksWithoutRemovingAndPopsInReverseOrder() {
        Stack<String> stack = new Stack<>();
        stack.push("first");
        stack.push("second");

        assertFalse(stack.isEmpty());
        assertEquals("second", stack.peek());
        assertEquals(2, stack.size());
        assertEquals("second", stack.pop());
        assertEquals("first", stack.pop());
        assertTrue(stack.isEmpty());
    }

    @Test
    void supportsIntegerElements() {
        Stack<Integer> stack = new Stack<>();
        stack.push(10);
        stack.push(20);

        Integer top = stack.pop();

        assertEquals(20, top);
        assertEquals(10, stack.peek());
        assertEquals(1, stack.size());
    }

    @Test
    void rejectsOperationsOnAnEmptyStack() {
        Stack<String> stack = new Stack<>();

        assertThrows(NoSuchElementException.class, () -> stack.peek());
        assertThrows(NoSuchElementException.class, () -> stack.pop());
    }

    @Test
    void rejectsNullWithoutChangingTheStack() {
        Stack<String> stack = new Stack<>();
        stack.push("kept");

        assertThrows(NullPointerException.class, () -> stack.push(null));
        assertEquals(1, stack.size());
        assertEquals("kept", stack.peek());
    }
}
