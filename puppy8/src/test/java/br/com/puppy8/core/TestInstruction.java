package br.com.puppy8.core;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class TestInstruction {

  @Test
  @DisplayName("decode() keeps the raw opcode and reports the instruction length")
  public void keepsOpcodeAndSize() {
    Instruction instruction = Instruction.decode(0xD012);
    assertTrue(instruction.opcode() == 0xD012);
    assertTrue(instruction.size() == 2);
  }

  @Test
  @DisplayName("decode() parses x, y, n, nn and nnn from the opcode nibbles")
  public void parsesOperandFields() {
    Instruction instruction = Instruction.decode(0xD012);
    assertTrue(instruction.x() == 0x0);
    assertTrue(instruction.y() == 0x1);
    assertTrue(instruction.n() == 0x2);
    assertTrue(instruction.nn() == 0x12);
    assertTrue(instruction.nnn() == 0x012);
  }

  @Test
  @DisplayName("decode() keeps the address operand for an ANNN instruction")
  public void parsesAddressOperand() {
    Instruction instruction = Instruction.decode(0xA1F2);
    assertTrue(instruction.x() == 0x1);
    assertTrue(instruction.nnn() == 0x1F2);
  }
}
