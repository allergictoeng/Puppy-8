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

  @Test
  @DisplayName("decode() returns the matching sealed record for pilot opcodes")
  public void decodesPilotOpcodesAsRecords() {
    assertTrue(Instruction.decode(0x00E0) instanceof Instruction.Cls);
    assertTrue(Instruction.decode(0x00EE) instanceof Instruction.Ret);
    assertTrue(Instruction.decode(0x1ABC) instanceof Instruction.Jp);
    assertTrue(Instruction.decode(0x2ABC) instanceof Instruction.Call);
    assertTrue(Instruction.decode(0xD012) instanceof Instruction.Drw);
    assertTrue(Instruction.decode(0x8128) instanceof Instruction.Unknown);
    assertTrue(Instruction.decode(0x6110) instanceof Instruction.LdVxNn);
  }

  @Test
  @DisplayName("decoded instructions expose their mnemonic through the record")
  public void decodedInstructionProvidesMnemonic() {
    assertTrue(Instruction.decode(0x6110).mnemonic().equals("LD V1, 0x10"));
  }

  @Test
  @DisplayName("shared formatting helpers render registers and hex operands")
  public void formattingHelpers() {
    assertTrue(Instruction.regOf(0xA).equals("VA"));
    assertTrue(Instruction.hex1Of(0x2).equals("0x2"));
    assertTrue(Instruction.hex2Of(0x12).equals("0x12"));
    assertTrue(Instruction.hex3Of(0x123).equals("0x123"));
  }
}
