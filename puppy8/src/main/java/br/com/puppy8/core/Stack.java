package br.com.puppy8.core;

import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Stack {

  private static final Logger LOGGER = Logger.getLogger(Stack.class.getName());

  static final int STACK_SIZE16 = 0x10;
  private int stackSize;
  private int[] stack;
  private int top = -1;
  private int size = 0;

  public Stack(int stackSize) {
    this.stackSize = stackSize;
    this.stack = new int[this.stackSize];
  }

  public int pop() {
    if (this.size == 0) return 0;

    this.size--;
    int result = this.stack[top];
    this.stack[top] = 0;
    this.top--;

    return result;
  }

  public boolean push(int i) {
    if (isFull()) return false;

    this.size++;
    this.stack[++top] = i;
    return true;
  }

  public boolean isFull() {
    return this.size == this.stackSize;
  }

  public int stackSize() {
    return this.size;
  }

  /** Non-destructive copy of the current entries (bottom to top). */
  public int[] snapshot() {
    int[] copy = new int[this.size];
    System.arraycopy(this.stack, 0, copy, 0, this.size);
    return copy;
  }

  /** Empties the stack (used by the debugger reset). */
  public void clearEntries() {
    Arrays.fill(this.stack, 0);
    this.size = 0;
    this.top = -1;
  }

  @Override
  public String toString() {
    return Arrays.toString(stack);
  }

  public void print() {
    if (LOGGER.isLoggable(Level.INFO)) {
      LOGGER.info(Arrays.toString(stack));
    }
  }
}
