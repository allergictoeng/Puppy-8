package br.com.puppy8.core;

import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Memory {

  private static final Logger LOGGER = Logger.getLogger(Memory.class.getName());

  public static final int SIZE_4096 = 0x1000;
  int[] memory;

  public Memory(int size) {
    this.memory = new int[size];
  }

  public int size() {
    return this.memory.length;
  }

  public int read(int adress) {
    return (memory[adress] & 0xFF);
  }

  public void write(int adress, int data) {
    memory[adress] = (data & 0xFF);
  }

  public void printFullMemory() {
    if (LOGGER.isLoggable(Level.INFO)) {
      LOGGER.info(Arrays.toString(memory));
    }
  }
}
