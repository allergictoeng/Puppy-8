package br.com.puppy8.core;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class TestFontSet {

  private Memory memory;
  private FontSet fontSet;

  @BeforeEach
  public void create() {
    memory = new Memory(Memory.SIZE_4096);
    fontSet = new FontSet(memory);
  }

  @Test
  @DisplayName("Loading the font set starts at address 0x50")
  public void testFontSetStartsAt0x50() {
    fontSet.loadFontSet();
    assertTrue(memory.read(0x50) == 0xF0);
    assertTrue(memory.read(0x4F) == 0x00);
  }

  @Test
  @DisplayName("Digit 0 is stored as its five-byte sprite")
  public void testDigitZeroSprite() {
    fontSet.loadFontSet();
    assertTrue(memory.read(0x50) == 0xF0);
    assertTrue(memory.read(0x51) == 0x90);
    assertTrue(memory.read(0x52) == 0x90);
    assertTrue(memory.read(0x53) == 0x90);
    assertTrue(memory.read(0x54) == 0xF0);
  }

  @Test
  @DisplayName("Digit 1 is stored right after digit 0")
  public void testDigitOneSprite() {
    fontSet.loadFontSet();
    assertTrue(memory.read(0x55) == 0x20);
    assertTrue(memory.read(0x56) == 0x60);
    assertTrue(memory.read(0x57) == 0x20);
    assertTrue(memory.read(0x58) == 0x20);
    assertTrue(memory.read(0x59) == 0x70);
  }

  @Test
  @DisplayName("Digit F is the last sprite, ending at address 0x9F")
  public void testDigitFSpriteEndsAt0x9F() {
    fontSet.loadFontSet();
    assertTrue(memory.read(0x9B) == 0xF0);
    assertTrue(memory.read(0x9C) == 0x80);
    assertTrue(memory.read(0x9D) == 0xF0);
    assertTrue(memory.read(0x9E) == 0x80);
    assertTrue(memory.read(0x9F) == 0x80);
    assertTrue(memory.read(0xA0) == 0x00);
  }

  @Test
  @DisplayName("All sixteen digits occupy 5 bytes each in memory")
  public void testAllDigitsArePresent() {
    fontSet.loadFontSet();
    for (int digit = 0; digit < 16; digit++) {
      assertTrue(memory.read(0x50 + digit * 5) != 0);
      assertTrue(memory.read(0x50 + digit * 5 + 4) != 0);
    }
  }
}
