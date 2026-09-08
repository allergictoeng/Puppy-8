package br.com.puppy8.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class TestStack {

  Stack stack;

  @BeforeEach
  public void create() {
    stack = new Stack(Stack.STACK_SIZE16);
  }

  @Test
  @DisplayName("A new stack is not full")
  public void stackEmpty() {
    assertFalse(stack.isFull());
  }

  @Test
  @DisplayName("push() grows the stack")
  public void pushInStack() {
    stack.push(1);
    assertTrue((stack.stackSize() == 1));
  }

  @Test
  @DisplayName("pop() returns the value on top")
  public void popInStack() {
    stack.push(2);
    assertTrue((stack.pop() == 2));
  }

  @Test
  @DisplayName("push() then pop() keeps the stack size in sync")
  public void pushAndPopInStack() {
    stack.push(2);
    stack.push(3);
    stack.pop();
    assertTrue((stack.stackSize() == 1));
  }

  @Test
  @DisplayName("toString() renders the stack contents")
  public void pushAndPopInStackString() {
    stack.push(5);
    stack.push(4);
    stack.push(3);
    stack.push(2);
    stack.push(1);
    stack.pop();
    assertTrue(stack.toString().equals("[5, 4, 3, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]"));
  }

  @Test
  @DisplayName("print() writes the stack contents to stdout")
  public void printStackContents() {
    assertTrue(
        captureStdout(() -> stack.print())
            .contains("[0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0]"));
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 2, 3})
  @DisplayName("Popping an empty stack returns 0 every time")
  public void popOnEmptyStackReturnsZero(int times) {
    for (int i = 0; i < times; i++) {
      assertTrue(stack.pop() == 0);
    }
    assertTrue(stack.stackSize() == 0);
  }

  @ParameterizedTest
  @ValueSource(ints = {1, 2, 3})
  @DisplayName("Pushing onto a full stack is refused")
  public void pushOnFullStackReturnsFalse(int times) {
    for (int i = 0; i < Stack.STACK_SIZE16; i++) {
      assertTrue(stack.push(i));
    }
    assertTrue(stack.isFull());
    for (int i = 0; i < times; i++) {
      assertTrue(!stack.push(0x10));
    }
  }

  private String captureStdout(Runnable action) {
    PrintStream originalOut = System.out;
    ByteArrayOutputStream buffer = new ByteArrayOutputStream();
    try {
      System.setOut(new PrintStream(buffer));
      action.run();
    } finally {
      System.setOut(originalOut);
    }
    return buffer.toString();
  }
}
