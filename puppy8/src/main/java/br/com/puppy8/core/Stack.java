package br.com.puppy8.core;

import java.util.Arrays;

/** The CHIP-8 call stack: sixteen call sites, no local state, nothing else. */
public class Stack {

  public static final int STACK_SIZE16 = 0x10;

  private final int[] callSites;
  private int count;

  public Stack(int size) {
    this.callSites = new int[size];
  }

  public int pop() {
    if (this.count == 0) return 0;

    return this.callSites[--this.count];
  }

  public boolean push(int callSite) {
    if (isFull()) return false;

    this.callSites[this.count++] = callSite;
    return true;
  }

  public boolean isFull() {
    return this.count == this.callSites.length;
  }

  public int stackSize() {
    return this.count;
  }

  /** Non-destructive copy of the live call sites, bottom to top. */
  public int[] snapshot() {
    return Arrays.copyOf(this.callSites, this.count);
  }

  /** Empties the stack (used by the debugger reset). */
  public void clearEntries() {
    Arrays.fill(this.callSites, 0);
    this.count = 0;
  }
}
