package br.com.puppy8.utils;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public class TestProgram {

  @TempDir File tempDir;

  private File writeRom(byte[] data) throws IOException {
    File rom = new File(tempDir, "rom.ch8");
    Files.write(rom.toPath(), data);
    return rom;
  }

  @Test
  @DisplayName("A Program can be created from an existing ROM file path")
  public void testCreatesProgramFromValidFile() throws IOException {
    File rom = writeRom(new byte[] {(byte) 0x61, (byte) 0x10});

    Program program = new Program(new String[] {rom.getPath()});

    assertTrue(program.dataStream() != null);
  }

  @Test
  @DisplayName("The data stream points at the ROM file contents")
  public void testDataStreamReadsRomContents() throws IOException {
    File rom = writeRom(new byte[] {(byte) 0x61, (byte) 0x10});

    Program program = new Program(new String[] {rom.getPath()});
    DataInputStream input = program.dataStream();

    assertTrue(input != null);
    assertTrue(input.read() == 0x61);
    assertTrue(input.read() == 0x10);
  }
}
