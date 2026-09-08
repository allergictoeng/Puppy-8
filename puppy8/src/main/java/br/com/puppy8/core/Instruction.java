package br.com.puppy8.core;

public final class Instruction {

  private final int opcode;
  private final int x;
  private final int y;
  private final int n;
  private final int nn;
  private final int nnn;

  private Instruction(int opcode, int x, int y, int n, int nn, int nnn) {
    this.opcode = opcode;
    this.x = x;
    this.y = y;
    this.n = n;
    this.nn = nn;
    this.nnn = nnn;
  }

  public static Instruction decode(int opcode) {
    return new Instruction(
        opcode,
        (opcode >> 8) & 0x0F,
        (opcode >> 4) & 0x0F,
        opcode & 0x000F,
        opcode & 0x00FF,
        opcode & 0x0FFF);
  }

  public int opcode() {
    return opcode;
  }

  /** High nibble register index (0-15). */
  public int x() {
    return x;
  }

  /** Second nibble register index (0-15). */
  public int y() {
    return y;
  }

  /** Low nibble, used as N (height, shift flag, sub-opcode...). */
  public int n() {
    return n;
  }

  /** Low byte, used as NN (literal or key/register operand). */
  public int nn() {
    return nn;
  }

  /** Lowest 12 bits, used as NNN (address). */
  public int nnn() {
    return nnn;
  }

  public int size() {
    return 2;
  }
}
