package br.com.puppy8.core;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Verifies the assembly text rendered by the Instruction records (mnemonic + formatLine). */
public class TestDisassembler {

  @Test
  @DisplayName("00E0 and 00EE disassemble to CLS and RET")
  public void zeroFamilyInstructions() {
    assertTrue(Instruction.decode(0x00E0).mnemonic().equals("CLS"));
    assertTrue(Instruction.decode(0x00EE).mnemonic().equals("RET"));
  }

  @Test
  @DisplayName("jumps and calls show the address operand")
  public void jumpsAndCalls() {
    assertTrue(Instruction.decode(0x1ABC).mnemonic().equals("JP 0xABC"));
    assertTrue(Instruction.decode(0x2ABC).mnemonic().equals("CALL 0xABC"));
    assertTrue(Instruction.decode(0xA123).mnemonic().equals("LD I, 0x123"));
    assertTrue(Instruction.decode(0xB123).mnemonic().equals("JP V0, 0x123"));
  }

  @Test
  @DisplayName("skips, loads and arithmetic show the register operands")
  public void registerInstructions() {
    assertTrue(Instruction.decode(0x3A12).mnemonic().equals("SE VA, 0x12"));
    assertTrue(Instruction.decode(0x4A12).mnemonic().equals("SNE VA, 0x12"));
    assertTrue(Instruction.decode(0x5AB0).mnemonic().equals("SE VA, VB"));
    assertTrue(Instruction.decode(0x6110).mnemonic().equals("LD V1, 0x10"));
    assertTrue(Instruction.decode(0x7110).mnemonic().equals("ADD V1, 0x10"));
    assertTrue(Instruction.decode(0x8120).mnemonic().equals("LD V1, V2"));
    assertTrue(Instruction.decode(0x8124).mnemonic().equals("ADD V1, V2"));
    assertTrue(Instruction.decode(0x8128).mnemonic().equals("UNK 0x8128"));
  }

  @Test
  @DisplayName("bitwise, shift, random and draw instructions")
  public void bitwiseShiftRandomAndDraw() {
    assertTrue(Instruction.decode(0x8121).mnemonic().equals("OR V1, V2"));
    assertTrue(Instruction.decode(0x8122).mnemonic().equals("AND V1, V2"));
    assertTrue(Instruction.decode(0x8123).mnemonic().equals("XOR V1, V2"));
    assertTrue(Instruction.decode(0x8125).mnemonic().equals("SUB V1, V2"));
    assertTrue(Instruction.decode(0x8127).mnemonic().equals("SUBN V1, V2"));
    assertTrue(Instruction.decode(0x8106).mnemonic().equals("SHR V1"));
    assertTrue(Instruction.decode(0x810E).mnemonic().equals("SHL V1"));
    assertTrue(Instruction.decode(0x9AB0).mnemonic().equals("SNE VA, VB"));
    assertTrue(Instruction.decode(0xC112).mnemonic().equals("RND V1, 0x12"));
    assertTrue(Instruction.decode(0xD012).mnemonic().equals("DRW V0, V1, 0x2"));
  }

  @Test
  @DisplayName("key and timer instructions")
  public void keyAndTimerInstructions() {
    assertTrue(Instruction.decode(0xE19E).mnemonic().equals("SKP V1"));
    assertTrue(Instruction.decode(0xE1A1).mnemonic().equals("SKNP V1"));
    assertTrue(Instruction.decode(0xF007).mnemonic().equals("LD V0, DT"));
    assertTrue(Instruction.decode(0xF10A).mnemonic().equals("LD V1, K"));
    assertTrue(Instruction.decode(0xF115).mnemonic().equals("LD DT, V1"));
    assertTrue(Instruction.decode(0xF218).mnemonic().equals("LD ST, V2"));
    assertTrue(Instruction.decode(0xF31E).mnemonic().equals("ADD I, V3"));
    assertTrue(Instruction.decode(0xF429).mnemonic().equals("LD F, V4"));
    assertTrue(Instruction.decode(0xF533).mnemonic().equals("LD B, V5"));
    assertTrue(Instruction.decode(0xF655).mnemonic().equals("LD [I], V6"));
    assertTrue(Instruction.decode(0xF765).mnemonic().equals("LD V7, [I]"));
  }

  @Test
  @DisplayName("unknown opcodes are reported without crashing")
  public void unknownOpcodes() {
    assertTrue(Instruction.decode(0x0123).mnemonic().equals("UNK 0x0123"));
    assertTrue(Instruction.decode(0x8FF8).mnemonic().equals("UNK 0x8FF8"));
    assertTrue(Instruction.decode(0xE000).mnemonic().equals("UNK 0xE000"));
    assertTrue(Instruction.decode(0xF000).mnemonic().equals("UNK 0xF000"));
  }

  @Test
  @DisplayName("formatLine() prefixes the raw opcode and address")
  public void formatsFullLine() {
    assertTrue(Instruction.decode(0x6110).formatLine(0x200).equals("200  6110  LD V1, 0x10"));
  }
}
