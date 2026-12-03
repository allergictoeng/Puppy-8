package br.com.puppy8.core;

import java.util.Random;

public sealed interface Instruction
    permits Instruction.Cls,
        Instruction.Ret,
        Instruction.Jp,
        Instruction.Call,
        Instruction.SeVxNn,
        Instruction.SneVxNn,
        Instruction.SeVxVy,
        Instruction.LdVxNn,
        Instruction.AddVxNn,
        Instruction.LdVxVy,
        Instruction.OrVxVy,
        Instruction.AndVxVy,
        Instruction.XorVxVy,
        Instruction.AddVxVy,
        Instruction.SubVxVy,
        Instruction.ShrVx,
        Instruction.SubnVxVy,
        Instruction.ShlVx,
        Instruction.SneVxVy,
        Instruction.LdIAddr,
        Instruction.JpV0Addr,
        Instruction.RndVxNn,
        Instruction.Drw,
        Instruction.SkpVx,
        Instruction.SknpVx,
        Instruction.LdVxDt,
        Instruction.LdVxK,
        Instruction.LdDtVx,
        Instruction.LdStVx,
        Instruction.AddIVx,
        Instruction.LdFVx,
        Instruction.LdBVx,
        Instruction.StoreV0Vx,
        Instruction.LoadV0Vx,
        Instruction.Unknown {

  int opcode();

  default int x() {
    return (opcode() >> 8) & 0x0F;
  }

  default int y() {
    return (opcode() >> 4) & 0x0F;
  }

  default int n() {
    return opcode() & 0x000F;
  }

  default int nn() {
    return opcode() & 0x00FF;
  }

  default int nnn() {
    return opcode() & 0x0FFF;
  }

  default int size() {
    return 2;
  }

  default String formatLine(int address) {
    return String.format("%03X  %04X  %s", address & 0x0FFF, opcode(), mnemonic());
  }

  void execute(CPU cpu);

  String mnemonic();

  static Instruction decode(int opcode) {
    switch (opcode & 0xF000) {
      case 0x0000:
        if (opcode == 0x00E0) return new Cls(opcode);
        if (opcode == 0x00EE) return new Ret(opcode);
        return new Unknown(opcode);
      case 0x1000:
        return new Jp(opcode);
      case 0x2000:
        return new Call(opcode);
      case 0x3000:
        return new SeVxNn(opcode);
      case 0x4000:
        return new SneVxNn(opcode);
      case 0x5000:
        return (opcode & 0x000F) == 0 ? new SeVxVy(opcode) : new Unknown(opcode);
      case 0x6000:
        return new LdVxNn(opcode);
      case 0x7000:
        return new AddVxNn(opcode);
      case 0x8000:
        switch (opcode & 0x000F) {
          case 0x0:
            return new LdVxVy(opcode);
          case 0x1:
            return new OrVxVy(opcode);
          case 0x2:
            return new AndVxVy(opcode);
          case 0x3:
            return new XorVxVy(opcode);
          case 0x4:
            return new AddVxVy(opcode);
          case 0x5:
            return new SubVxVy(opcode);
          case 0x6:
            return new ShrVx(opcode);
          case 0x7:
            return new SubnVxVy(opcode);
          case 0xE:
            return new ShlVx(opcode);
          default:
            return new Unknown(opcode);
        }
      case 0x9000:
        return (opcode & 0x000F) == 0 ? new SneVxVy(opcode) : new Unknown(opcode);
      case 0xA000:
        return new LdIAddr(opcode);
      case 0xB000:
        return new JpV0Addr(opcode);
      case 0xC000:
        return new RndVxNn(opcode);
      case 0xD000:
        return new Drw(opcode);
      case 0xE000:
        switch (opcode & 0x00FF) {
          case 0x9E:
            return new SkpVx(opcode);
          case 0xA1:
            return new SknpVx(opcode);
          default:
            return new Unknown(opcode);
        }
      case 0xF000:
        switch (opcode & 0x00FF) {
          case 0x07:
            return new LdVxDt(opcode);
          case 0x0A:
            return new LdVxK(opcode);
          case 0x15:
            return new LdDtVx(opcode);
          case 0x18:
            return new LdStVx(opcode);
          case 0x1E:
            return new AddIVx(opcode);
          case 0x29:
            return new LdFVx(opcode);
          case 0x33:
            return new LdBVx(opcode);
          case 0x55:
            return new StoreV0Vx(opcode);
          case 0x65:
            return new LoadV0Vx(opcode);
          default:
            return new Unknown(opcode);
        }
      default:
        return new Unknown(opcode);
    }
  }

  static String regOf(int value) {
    return "V" + digitOf(value);
  }

  static String hex1Of(int value) {
    return "0x" + digitOf(value);
  }

  static String hex2Of(int value) {
    return "0x" + digitOf(value >> 4) + digitOf(value);
  }

  static String hex3Of(int value) {
    return "0x" + digitOf(value >> 8) + digitOf(value >> 4) + digitOf(value);
  }

  static String hex4Of(int value) {
    return "" + digitOf(value >> 12) + digitOf(value >> 8) + digitOf(value >> 4) + digitOf(value);
  }

  static char digitOf(int value) {
    return Character.toUpperCase(Character.forDigit(value & 0x0F, 16));
  }

  /** 00E0 - clear the screen. */
  record Cls(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.clearDisplay();
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "CLS";
    }
  }

  /** 00EE - return from a subroutine. */
  record Ret(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.setProgramCounter(cpu.popCallFrame() + 2);
    }

    @Override
    public String mnemonic() {
      return "RET";
    }
  }

  /** 1NNN - jump to address NNN. */
  record Jp(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.setProgramCounter(nnn());
    }

    @Override
    public String mnemonic() {
      return "JP " + hex3Of(nnn());
    }
  }

  /** 2NNN - call subroutine at address NNN. */
  record Call(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.pushCallFrame(cpu.getProgramCounter());
      cpu.setProgramCounter(nnn());
    }

    @Override
    public String mnemonic() {
      return "CALL " + hex3Of(nnn());
    }
  }

  /** 3XNN - skip next instruction if VX equals NN. */
  record SeVxNn(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      boolean equal = cpu.readInRegister(x()) == nn();
      cpu.setProgramCounter(cpu.getProgramCounter() + (equal ? 4 : 2));
    }

    @Override
    public String mnemonic() {
      return "SE " + regOf(x()) + ", " + hex2Of(nn());
    }
  }

  /** 4XNN - skip next instruction if VX differs from NN. */
  record SneVxNn(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      boolean different = cpu.readInRegister(x()) != nn();
      cpu.setProgramCounter(cpu.getProgramCounter() + (different ? 4 : 2));
    }

    @Override
    public String mnemonic() {
      return "SNE " + regOf(x()) + ", " + hex2Of(nn());
    }
  }

  /** 5XY0 - skip next instruction if VX equals VY. */
  record SeVxVy(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      boolean equal = cpu.readInRegister(x()) == cpu.readInRegister(y());
      cpu.setProgramCounter(cpu.getProgramCounter() + (equal ? 4 : 2));
    }

    @Override
    public String mnemonic() {
      return "SE " + regOf(x()) + ", " + regOf(y());
    }
  }

  /** 6XNN - set VX to NN. */
  record LdVxNn(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.writeInRegister(x(), nn());
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "LD " + regOf(x()) + ", " + hex2Of(nn());
    }
  }

  /** 7XNN - add NN to VX. */
  record AddVxNn(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.writeInRegister(x(), cpu.readInRegister(x()) + nn());
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "ADD " + regOf(x()) + ", " + hex2Of(nn());
    }
  }

  /** 8XY0 - set VX to the value of VY. */
  record LdVxVy(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.writeInRegister(x(), cpu.readInRegister(y()));
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "LD " + regOf(x()) + ", " + regOf(y());
    }
  }

  /** 8XY1 - VX = VX OR VY. */
  record OrVxVy(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.writeInRegister(x(), cpu.readInRegister(x()) | cpu.readInRegister(y()));
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "OR " + regOf(x()) + ", " + regOf(y());
    }
  }

  /** 8XY2 - VX = VX AND VY. */
  record AndVxVy(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.writeInRegister(x(), cpu.readInRegister(x()) & cpu.readInRegister(y()));
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "AND " + regOf(x()) + ", " + regOf(y());
    }
  }

  /** 8XY3 - VX = VX XOR VY. */
  record XorVxVy(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.writeInRegister(x(), cpu.readInRegister(x()) ^ cpu.readInRegister(y()));
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "XOR " + regOf(x()) + ", " + regOf(y());
    }
  }

  /** 8XY4 - add VY to VX (carry flag set above 0xF). */
  record AddVxVy(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      int result = cpu.readInRegister(x()) + cpu.readInRegister(y());
      cpu.writeInRegister(0xF, result > 0xF ? 1 : 0);
      cpu.writeInRegister(x(), result);
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "ADD " + regOf(x()) + ", " + regOf(y());
    }
  }

  /** 8XY5 - VX = VX - VY. */
  record SubVxVy(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      int vx = cpu.readInRegister(x());
      int vy = cpu.readInRegister(y());
      cpu.writeInRegister(0xF, vx > vy ? 1 : 0);
      cpu.writeInRegister(x(), vx - vy);
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "SUB " + regOf(x()) + ", " + regOf(y());
    }
  }

  /** 8XY6 - shift VX right by one, VF = 1 when the low nibble was 1. */
  record ShrVx(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      int vx = cpu.readInRegister(x());
      cpu.writeInRegister(0xF, (vx & 0x000F) == 1 ? 1 : 0);
      cpu.writeInRegister(x(), vx >> 1);
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "SHR " + regOf(x());
    }
  }

  /** 8XY7 - VX = VY - VX. */
  record SubnVxVy(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      int vx = cpu.readInRegister(x());
      int vy = cpu.readInRegister(y());
      cpu.writeInRegister(0xF, vy > vx ? 1 : 0);
      cpu.writeInRegister(x(), vy - vx);
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "SUBN " + regOf(x()) + ", " + regOf(y());
    }
  }

  /** 8XYE - shift VX left by one, VF = 1 when the low nibble was 1. */
  record ShlVx(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      int vx = cpu.readInRegister(x());
      cpu.writeInRegister(0xF, (vx & 0x000F) == 1 ? 1 : 0);
      cpu.writeInRegister(x(), vx << 1);
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "SHL " + regOf(x());
    }
  }

  /** 9XY0 - skip next instruction if VX differs from VY. */
  record SneVxVy(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      boolean different = cpu.readInRegister(x()) != cpu.readInRegister(y());
      cpu.setProgramCounter(cpu.getProgramCounter() + (different ? 4 : 2));
    }

    @Override
    public String mnemonic() {
      return "SNE " + regOf(x()) + ", " + regOf(y());
    }
  }

  /** ANNN - set I to address NNN. */
  record LdIAddr(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.setIndex(nnn());
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "LD I, " + hex3Of(nnn());
    }
  }

  /** BNNN - jump to NNN plus the current index register. */
  record JpV0Addr(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.setProgramCounter(cpu.getIndex() + nnn());
    }

    @Override
    public String mnemonic() {
      return "JP V0, " + hex3Of(nnn());
    }
  }

  /** CXNN - VX = random byte AND NN. */
  record RndVxNn(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.writeInRegister(x(), nn() & new Random().nextInt(0x100));
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "RND " + regOf(x()) + ", " + hex2Of(nn());
    }
  }

  /** DXYN - draw an N-byte sprite at (VX, VY). */
  record Drw(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      int registerX = cpu.readInRegister(x());
      int registerY = cpu.readInRegister(y());
      int nibble = n();
      cpu.writeInRegister(0xF, 0x0);

      for (int rowY = 0; rowY < nibble; rowY++) {
        int line = cpu.readMemory(cpu.getIndex() + rowY);
        int resultY = (registerY + rowY) % 32;

        for (int colX = 0; colX < 8; colX++) {
          int pixel = line & (0x80 >> colX);
          if (pixel != 0) {
            int resultX = (registerX + colX) % 64;
            int indexLocal = resultX + resultY * 64;
            int pixelValue = cpu.readPixel(indexLocal);

            if (pixelValue == 1) {
              cpu.writeInRegister(0xF, 0x1);
            }
            cpu.writePixel(indexLocal, pixelValue ^ 1);
          }
        }
      }

      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
      cpu.repaintDisplay();
    }

    @Override
    public String mnemonic() {
      return "DRW " + regOf(x()) + ", " + regOf(y()) + ", " + hex1Of(n());
    }
  }

  /** EX9E - skip next instruction if the key in VX is pressed. */
  record SkpVx(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      int held = cpu.getKeyPressed();
      boolean pressed = held >= 0 && held == cpu.readInRegister(x());
      cpu.setProgramCounter(cpu.getProgramCounter() + (pressed ? 4 : 2));
    }

    @Override
    public String mnemonic() {
      return "SKP " + regOf(x());
    }
  }

  /** EXA1 - skip next instruction if the key in VX is not pressed. */
  record SknpVx(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      int held = cpu.getKeyPressed();
      boolean pressed = held >= 0 && held == cpu.readInRegister(x());
      cpu.setProgramCounter(cpu.getProgramCounter() + (pressed ? 2 : 4));
    }

    @Override
    public String mnemonic() {
      return "SKNP " + regOf(x());
    }
  }

  /** FX07 - set VX to the delay timer value. */
  record LdVxDt(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.writeInRegister(x(), cpu.getDelayTimer());
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "LD " + regOf(x()) + ", DT";
    }
  }

  /** FX0A - wait for a key press (non-blocking) and store it in VX. */
  record LdVxK(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      int key = cpu.getKeyPressed();
      if (key < 0) {
        return;
      }
      cpu.writeInRegister(x(), key);
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "LD " + regOf(x()) + ", K";
    }
  }

  /** FX15 - set the delay timer to VX. */
  record LdDtVx(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.setDelayTimer(cpu.readInRegister(x()));
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "LD DT, " + regOf(x());
    }
  }

  /** FX18 - set the sound timer to VX. */
  record LdStVx(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.setSoundTimer(cpu.readInRegister(x()));
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "LD ST, " + regOf(x());
    }
  }

  /** FX1E - add VX to I. */
  record AddIVx(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.setIndex(cpu.getIndex() + cpu.readInRegister(x()));
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "ADD I, " + regOf(x());
    }
  }

  /** FX29 - set I to the font sprite address of the digit in VX. */
  record LdFVx(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.setIndex(0x050 + cpu.readInRegister(x()) * 5);
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "LD F, " + regOf(x());
    }
  }

  /** FX33 - store the BCD of VX at I, I+1, I+2. */
  record LdBVx(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      int value = cpu.readInRegister(x());
      cpu.writeMemory(cpu.getIndex(), (value - (value % 100)) / 100);
      value %= 100;
      cpu.writeMemory(cpu.getIndex() + 1, (value - (value % 10)) / 10);
      cpu.writeMemory(cpu.getIndex() + 2, value % 10);
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "LD B, " + regOf(x());
    }
  }

  /** FX55 - store V0..VX at address I. */
  record StoreV0Vx(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      for (int i = 0; i <= x(); i++) {
        cpu.writeMemory(cpu.getIndex() + i, cpu.readInRegister(i));
      }
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "LD [I], " + regOf(x());
    }
  }

  /** FX65 - load V0..VX from address I and advance I. */
  record LoadV0Vx(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      for (int i = 0; i <= x(); i++) {
        cpu.writeInRegister(i, cpu.readMemory(cpu.getIndex() + i));
      }
      cpu.setIndex(cpu.getIndex() + x() + 1);
      cpu.setProgramCounter(cpu.getProgramCounter() + 2);
    }

    @Override
    public String mnemonic() {
      return "LD " + regOf(x()) + ", [I]";
    }
  }

  /** Any opcode outside the implemented set: logs and skips. */
  record Unknown(int opcode) implements Instruction {
    @Override
    public void execute(CPU cpu) {
      cpu.handleUnknownInstruction();
    }

    @Override
    public String mnemonic() {
      return "UNK 0x" + hex4Of(opcode());
    }
  }
}
