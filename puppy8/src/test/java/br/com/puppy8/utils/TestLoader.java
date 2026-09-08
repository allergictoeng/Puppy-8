package br.com.puppy8.utils;

import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.puppy8.core.Memory;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class TestLoader {

  @TempDir File tempDir;

  private File writeRom(byte[] data) throws IOException {
    File rom = new File(tempDir, "rom.ch8");
    Files.write(rom.toPath(), data);
    return rom;
  }

  @Test
  @DisplayName("Loader writes the ROM bytes starting at address 0x200")
  public void testLoadsRomFromAddress200() throws IOException {
    byte[] data = {(byte) 0x00, (byte) 0xE0, (byte) 0x61, (byte) 0x10};
    File rom = writeRom(data);
    Memory memory = new Memory(Memory.SIZE_4096);
    Program program = new Program(new String[] {rom.getPath()});

    new Loader(program, memory);

    assertTrue(memory.read(0x200) == 0x00);
    assertTrue(memory.read(0x201) == 0xE0);
    assertTrue(memory.read(0x202) == 0x61);
    assertTrue(memory.read(0x203) == 0x10);
    assertTrue(memory.read(0x204) == 0x00);
    assertTrue(memory.read(0x1FF) == 0x00);
  }

  @Test
  @DisplayName("An empty ROM leaves the memory untouched")
  public void testLoadsEmptyRom() throws IOException {
    File rom = writeRom(new byte[0]);
    Memory memory = new Memory(Memory.SIZE_4096);
    Program program = new Program(new String[] {rom.getPath()});

    new Loader(program, memory);

    assertTrue(memory.read(0x200) == 0x00);
  }
}
