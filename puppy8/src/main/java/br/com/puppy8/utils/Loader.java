package br.com.puppy8.utils;

import br.com.puppy8.core.Memory;
import java.io.DataInputStream;
import java.io.IOException;

public class Loader {
  private static final int MEMORY_OFFSET = 0x200;
  private Memory memory;
  private Program program;

  public Loader(Program program, Memory memory) {
    this.program = program;
    this.memory = memory;
    load();
  }

  private void load() {
    DataInputStream inputStream = this.program.dataStream();
    int address = MEMORY_OFFSET;

    try {
      while (inputStream.available() > 0) {
        int value = inputStream.readByte();
        memory.write(address, value);
        address++;
      }
    } catch (IOException e) {
      e.printStackTrace();
    }
  }
}
