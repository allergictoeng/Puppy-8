package br.com.puppy8.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class TestMemory {

  private Memory memory;

  @BeforeEach
  public void create() {
    memory = new Memory(Memory.SIZE_4096);
  }

  @Test
  @DisplayName("Memory is 4096 bytes long")
  public void checkMemorySize() {
    assertTrue((memory.size() == 4096));
  }

  @Test
  @DisplayName("Reading an unwritten address returns 0")
  public void readInMemory() {
    assertTrue(memory.read(0x0000) == 0);
  }

  @Test
  @DisplayName("Write and read back a value at the same address")
  public void writeInMemory() {
    memory.write(0x000A, 0x003C);
    assertTrue((memory.read(0x000A) == 0x003C));
    assertFalse((memory.read(0x000B) == 0x003C));
  }

  @Test
  @DisplayName("printFullMemory() writes the memory contents to stdout")
  public void printFullMemoryOutput() {
    assertTrue(captureStdout(() -> memory.printFullMemory()).contains("[0, 0, 0,"));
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
