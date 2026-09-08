package br.com.puppy8.core;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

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
  @DisplayName("printFullMemory() logs the memory contents")
  public void printFullMemoryOutput() {
    memory.printFullMemory();
  }

}
