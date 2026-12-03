package br.com.puppy8.core;

import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.puppy8.peripherals.Peripherals;
import br.com.puppy8.peripherals.Screen;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class TestCPU {

  private Memory memory;
  private CPU cpu;
  private Peripherals peripherals;
  private volatile int pressedKey = -1;
  private boolean soundStarted;
  private boolean soundStopped;
  private int soundPlayCount;
  private int soundStopCount;

  @BeforeEach
  public void create() {
    memory = new Memory(Memory.SIZE_4096);
    peripherals =
        new Peripherals() {
          private final Screen screen = new Screen(Screen.SCREEN_SIZE);

          @Override
          public void repaintScreen() {}

          @Override
          public void clearScreen() {
            screen.clearScreen();
          }

          @Override
          public int readPixelValue(int indexLocal) {
            return screen.readPixelValue(indexLocal);
          }

          @Override
          public void writePixelValue(int indexLocal, int value) {
            screen.writePixelValue(indexLocal, value);
          }

          @Override
          public void playSound() {
            soundStarted = true;
            soundPlayCount++;
          }

          @Override
          public void stopSound() {
            soundStopped = true;
            soundStopCount++;
          }

          @Override
          public int getKeyPressed() {
            return pressedKey;
          }
        };
    cpu = new CPU(memory, peripherals);
  }

  @Test
  @DisplayName("00E0 - clear the screen")
  public void testClearScreen() {
    peripherals.writePixelValue(100, 0x2);
    cpu.decode(0x00E0);
    assertTrue(peripherals.readPixelValue(100) == 0x0);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("00EE - return from a subroutine")
  public void testReturnFromASubroutine() {
    cpu.decode(0x2EEE);
    assertTrue(cpu.getProgramCounter() == 0xEEE);
    cpu.decode(0x00EE);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("Write and read a V register")
  public void testWriteAndReadRegisters() {
    cpu.writeInRegister(0x01, 0x3c);
    assertTrue(cpu.readInRegister(0x01) == 0x3c);
  }

  @Test
  @DisplayName("1NNN - jump to address NNN")
  public void testJumpsToAddressNNN() {
    cpu.decode(0x1EEE);
    assertTrue(cpu.getProgramCounter() == 0xEEE);
  }

  @Test
  @DisplayName("2NNN - call subroutine at address NNN")
  public void testCallsSubroutineAt() {
    cpu.decode(0x2EEE);
    assertTrue(cpu.getStack().stackSize() == 1);
    assertTrue(cpu.getProgramCounter() == 0xEEE);
  }

  @Test
  @DisplayName("3XNN - skip next if VX equals NN")
  public void testSkipsNextInstrIfVXEqualsNN() {
    cpu.decode(0x3127);
    assertTrue(cpu.getProgramCounter() == 0x202);

    cpu.decode(0x3230);
    assertTrue(cpu.getProgramCounter() == 0x204);

    cpu.decode(0x3055);
    assertTrue(cpu.getProgramCounter() == 0x206);
  }

  @Test
  @DisplayName("4XNN - skip next if VX differs from NN")
  public void testSkipsNextInstrIfVXDoesnEqualNN() {
    cpu.decode(0x4127);
    assertTrue(cpu.getProgramCounter() != 0x202);

    cpu.decode(0x4230);
    assertTrue(cpu.getProgramCounter() != 0x204);

    cpu.decode(0x4055);
    assertTrue(cpu.getProgramCounter() != 0x206);
  }

  @Test
  @DisplayName("5XY0 - skip next if VX equals VY")
  public void testSkipsNextInstrIfVXEqualsVY() {
    cpu.writeInRegister(0, 0x30);
    cpu.writeInRegister(1, 0x30);
    cpu.decode(0x5010);
    assertTrue(cpu.getProgramCounter() == 0x204);

    cpu.writeInRegister(0, 0x41);
    cpu.writeInRegister(1, 0x20);
    cpu.decode(0x5010);
    assertTrue(cpu.getProgramCounter() == 0x206);
  }

  @Test
  @DisplayName("6XNN - set VX to NN")
  public void testSetsVXToNN() {
    cpu.decode(0x6110);
    assertTrue(cpu.readInRegister(1) == 0x10);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("7XNN - add NN to VX")
  public void testAddsNNToVX() {
    cpu.writeInRegister(1, 0x10);
    cpu.decode(0x7110);
    assertTrue(cpu.readInRegister(1) == 0x20);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("8XY0 - set VX to the value of VY")
  public void testSetsVXToTheValueOfVY() {
    cpu.writeInRegister(2, 0x10);
    cpu.decode(0x8120);
    assertTrue(cpu.readInRegister(1) == 0x10);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("8XY1 - VX = VX OR VY")
  public void testBitwiseOR() {
    cpu.writeInRegister(1, 0x10);
    cpu.writeInRegister(2, 0x11);
    cpu.decode(0x8121);
    assertTrue(cpu.readInRegister(1) == 0x11);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("8XY2 - VX = VX AND VY")
  public void testBitwiseAND() {
    cpu.writeInRegister(1, 0x10);
    cpu.writeInRegister(2, 0x11);
    cpu.decode(0x8122);
    assertTrue(cpu.readInRegister(1) == 0x10);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("8XY3 - VX = VX XOR VY")
  public void testBitwiseXOR() {
    cpu.writeInRegister(1, 0x10);
    cpu.writeInRegister(2, 0x11);
    cpu.decode(0x8123);
    assertTrue(cpu.readInRegister(1) == 0x1);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("8XY4 - add VY to VX (sets carry flag)")
  public void testAddsVYToVXWithCarry() {
    cpu.writeInRegister(1, 0x10);
    cpu.writeInRegister(2, 0x11);
    cpu.decode(0x8124);
    assertTrue(cpu.readInRegister(0x1) == 0x21);
    assertTrue(cpu.readInRegister(0xF) == 0x1);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("8XY4 - add VY to VX (no carry flag)")
  public void testAddsVYToVXWithoutCarry() {
    cpu.writeInRegister(1, 0x5);
    cpu.writeInRegister(2, 0x7);
    cpu.decode(0x8124);
    assertTrue(cpu.readInRegister(0x1) == 0xC);
    assertTrue(cpu.readInRegister(0xF) == 0x0);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("8XY5 - VX = VX minus VY (sets borrow flag)")
  public void testSubtracVYFromVXTheresABorrow() {
    cpu.writeInRegister(1, 0x5);
    cpu.writeInRegister(2, 0xA);
    cpu.decode(0x8125);
    assertTrue(cpu.readInRegister(0x1) == 0xFB);
    assertTrue(cpu.readInRegister(0xF) == 0x0);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("8XY5 - VX = VX minus VY (no borrow flag)")
  public void testSubtracVYFromVXIsntABorrow() {
    cpu.writeInRegister(1, 0xA);
    cpu.writeInRegister(2, 0x5);
    cpu.decode(0x8125);
    assertTrue(cpu.readInRegister(0x1) == 0x5);
    assertTrue(cpu.readInRegister(0xF) == 0x1);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("8XY6 - shift VX one bit to the right")
  public void testShiftsVXToTheRightBy1() {
    cpu.writeInRegister(1, 0x17);
    cpu.decode(0x8106);
    assertTrue(cpu.readInRegister(0x1) == 0xB);
    assertTrue(cpu.readInRegister(0xF) == 0x0);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("8XY7 - VX = VY minus VX (sets borrow flag)")
  public void testSetsVXToVYMinusVXTheresABorrow() {
    cpu.writeInRegister(1, 0x5);
    cpu.writeInRegister(2, 0xF);
    cpu.decode(0x8127);
    assertTrue(cpu.readInRegister(0x1) == 0xA);
    assertTrue(cpu.readInRegister(0xF) == 0x1);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("8XY7 - VX = VY minus VX (no borrow flag)")
  public void testSetsVXToVYMinusVXIsntABorrow() {
    cpu.writeInRegister(1, 0xF);
    cpu.writeInRegister(2, 0xA);
    cpu.decode(0x8127);
    assertTrue(cpu.readInRegister(0x1) == 0xFB);
    assertTrue(cpu.readInRegister(0xF) == 0x0);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("8XYE - shift VX one bit to the left")
  public void testShiftsVXtoTheLeftBy1() {
    cpu.writeInRegister(1, 0x17);
    cpu.decode(0x810E);
    assertTrue(cpu.readInRegister(0x1) == 0x2E);
    assertTrue(cpu.readInRegister(0xF) == 0x0);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("9XY0 - skip next if VX differs from VY")
  public void testSkipsNextInstructionIfVXdoesnEqualVY() {
    cpu.writeInRegister(1, 0x10);
    cpu.writeInRegister(2, 0x11);
    cpu.decode(0x9120);
    assertTrue(cpu.getProgramCounter() == 0x204);
  }

  @Test
  @DisplayName("ANNN - set I to address NNN")
  public void testSetsItoAddressNNN() {
    cpu.decode(0xAFF0);
    assertTrue(cpu.getIndex() == 0xFF0);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("BNNN - jump to address NNN + V0")
  public void testJumpsAddressNNNPlusV0() {
    cpu.decode(0xA010);
    cpu.decode(0xB110);
    assertTrue(cpu.getIndex() == 0x010);
    assertTrue(cpu.getProgramCounter() == 0x120);
  }

  @Test
  @DisplayName("CXNN - VX = random number AND NN")
  public void testSetsVXResultOfABitwiseAndOperationOnARandomNumber() {
    cpu.decode(0xC111);
    int register = cpu.readInRegister(0x1);
    assertTrue((register >= 0x000) && (register <= 0x100));
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("8XY6 - store the shifted-out bit in VF")
  public void testShiftsVXToTheRightBy1SetsVFWhenBitShiftedOut() {
    cpu.writeInRegister(1, 0x11);
    cpu.decode(0x8106);
    assertTrue(cpu.readInRegister(0x1) == 0x8);
    assertTrue(cpu.readInRegister(0xF) == 0x1);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("8XYE - store the shifted-out bit in VF")
  public void testShiftsVXtoTheLeftBy1SetsVFWhenBitShiftedOut() {
    cpu.writeInRegister(1, 0x01);
    cpu.decode(0x810E);
    assertTrue(cpu.readInRegister(0x1) == 0x2);
    assertTrue(cpu.readInRegister(0xF) == 0x1);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("DXYN - draw an N-byte sprite at (VX, VY)")
  public void testDrawsASprite() {
    cpu.decode(0xA300);
    memory.write(0x300, 0xF0);
    memory.write(0x301, 0x90);

    cpu.writeInRegister(0x0, 0x2);
    cpu.writeInRegister(0x1, 0x3);
    cpu.decode(0xD012);

    assertTrue(cpu.readInRegister(0xF) == 0x0);
    assertTrue(peripherals.readPixelValue(194) == 0x1);
    assertTrue(peripherals.readPixelValue(192) == 0x0);
    assertTrue(cpu.getProgramCounter() == 0x204);

    cpu.decode(0xD012);

    assertTrue(cpu.readInRegister(0xF) == 0x1);
    assertTrue(peripherals.readPixelValue(194) == 0x0);
    assertTrue(cpu.getProgramCounter() == 0x206);
  }

  @Test
  @DisplayName("EX9E - skip next if the key in VX is pressed")
  public void testSkipsTheNextInstructionIfTheKeyStoredInVXIsPressed() {
    cpu.writeInRegister(0x1, 0x5);
    this.pressedKey = 0x5;
    cpu.decode(0xE19E);
    assertTrue(cpu.getProgramCounter() == 0x204);

    this.pressedKey = -1;
    cpu.decode(0xE19E);
    assertTrue(cpu.getProgramCounter() == 0x206);
  }

  @Test
  @DisplayName("EXA1 - skip next if the key in VX is not pressed")
  public void testSkipsTheNextInstructionIfTheKeyStoredInVXisNPressed() {
    cpu.writeInRegister(0x1, 0x5);
    this.pressedKey = 0x3;
    cpu.decode(0xE1A1);
    assertTrue(cpu.getProgramCounter() == 0x204);

    this.pressedKey = 0x5;
    cpu.decode(0xE1A1);
    assertTrue(cpu.getProgramCounter() == 0x206);
  }

  @Test
  @DisplayName("FX07 - set VX to the delay timer value")
  public void testSetsVXToTheValueOfTheDelayTimer() {
    cpu.writeInRegister(0x2, 0x1E);
    cpu.decode(0xF215);
    cpu.decode(0xF107);
    assertTrue(cpu.readInRegister(0x1) == 0x1E);
    assertTrue(cpu.getProgramCounter() == 0x204);
  }

  @Test
  @DisplayName("FX15 - set the delay timer to VX")
  public void testSetsTheDelayTimerToVX() {
    cpu.writeInRegister(0x3, 0x3C);
    cpu.decode(0xF315);
    cpu.decode(0xF107);
    assertTrue(cpu.readInRegister(0x1) == 0x3C);
    assertTrue(cpu.getProgramCounter() == 0x204);
  }

  @Test
  @DisplayName("FX18 - set the sound timer to VX")
  public void testSetsTheSoundTimerToVX() {
    cpu.writeInRegister(0x1, 0x0F);
    cpu.decode(0xF118);
    assertTrue(cpu.getSoundTimer() == 0x0F);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("FX1E - add VX to I")
  public void testAddsVXToI() {
    cpu.decode(0xA010);
    cpu.writeInRegister(0x3, 0x05);
    cpu.decode(0xF31E);
    assertTrue(cpu.getIndex() == 0x015);
    assertTrue(cpu.getProgramCounter() == 0x204);
  }

  @Test
  @DisplayName("FX29 - set I to the font sprite address of the digit in VX")
  public void testSetsIToTheLocationOfTheSpriteForTheCharacterInVX() {
    cpu.writeInRegister(0x4, 0x0B);
    cpu.decode(0xF429);
    assertTrue(cpu.getIndex() == 0x087);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("FX33 - store the BCD of VX at I")
  public void testStoresTheBinaryCodedDecimalRepresentationOfVX() {
    cpu.decode(0xA300);
    cpu.writeInRegister(0x3, 0x7B);
    cpu.decode(0xF333);
    assertTrue(memory.read(0x300) == 0x1);
    assertTrue(memory.read(0x301) == 0x2);
    assertTrue(memory.read(0x302) == 0x3);
    assertTrue(cpu.getProgramCounter() == 0x204);
  }

  @Test
  @DisplayName("FX55 - store registers V0..VX at address I")
  public void testStoresV0ToVXInMemoryStartingAtAddressI() {
    cpu.writeInRegister(0x0, 0x0A);
    cpu.writeInRegister(0x1, 0x0B);
    cpu.writeInRegister(0x2, 0x0C);
    cpu.decode(0xA400);
    cpu.decode(0xF255);
    assertTrue(memory.read(0x400) == 0x0A);
    assertTrue(memory.read(0x401) == 0x0B);
    assertTrue(memory.read(0x402) == 0x0C);
    assertTrue(cpu.getProgramCounter() == 0x204);
  }

  @Test
  @DisplayName("FX65 - load registers V0..VX from address I")
  public void testFillsV0ToVXWithValuesFromMemoryStartingAtAddressI() {
    memory.write(0x500, 0x0D);
    memory.write(0x501, 0x0E);
    memory.write(0x502, 0x0F);
    cpu.decode(0xA500);
    cpu.decode(0xF265);
    assertTrue(cpu.readInRegister(0x0) == 0x0D);
    assertTrue(cpu.readInRegister(0x1) == 0x0E);
    assertTrue(cpu.readInRegister(0x2) == 0x0F);
    assertTrue(cpu.getProgramCounter() == 0x204);
  }

  @Test
  @DisplayName("Fetch, decode and execute one full instruction")
  public void testFetchDecodeExecuteCycle() {
    memory.write(0x200, 0x61);
    memory.write(0x201, 0x10);
    cpu.fetchDecodeExecuteCycle();
    assertTrue(cpu.readInRegister(0x1) == 0x10);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("FX0A - wait for a key press and store it in VX")
  public void testKeyPressIsAwaitedAndThenStoredInVX() {
    this.pressedKey = 0x7;
    cpu.decode(0xF10A);
    assertTrue(cpu.readInRegister(0x1) == 0x7);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("printRegisters() logs the registers")
  public void printRegistersOutput() {
    cpu.printRegisters();
  }

  @Test
  @DisplayName("printPC() logs the program counter")
  public void printPCOutput() {
    cpu.printPC();
  }

  @Test
  @DisplayName("printIndex() logs the index register")
  public void printIndexOutput() {
    cpu.printIndex();
  }

  @Test
  @DisplayName("printStack() logs the stack contents")
  public void printStackOutput() {
    cpu.printStack();
  }

  @Test
  @DisplayName("printFullMemory() logs the memory contents")
  public void printFullMemoryOutput() {
    cpu.printFullMemory();
  }

  @ParameterizedTest
  @ValueSource(ints = {0x27, 0x30, 0x55})
  @DisplayName("3XNN - skips the next instruction when VX equals NN")
  public void skipsNextWhenVXEqualsNN(int nn) {
    cpu.writeInRegister(0x1, nn);
    cpu.decode(0x3100 | nn);
    assertTrue(cpu.getProgramCounter() == 0x204);
  }

  @ParameterizedTest
  @ValueSource(ints = {0x27, 0x30, 0x55})
  @DisplayName("4XNN - does not skip when VX equals NN")
  public void doesNotSkipWhenVXEqualsNN(int nn) {
    cpu.writeInRegister(0x1, nn);
    cpu.decode(0x4100 | nn);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @ParameterizedTest
  @ValueSource(ints = {0x10, 0x55, 0xFF})
  @DisplayName("9XY0 - does not skip when VX equals VY")
  public void doesNotSkipWhenVXEqualsVY(int value) {
    cpu.writeInRegister(0x1, value);
    cpu.writeInRegister(0x2, value);
    cpu.decode(0x9120);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("FX15/FX07 - the delay timer ticks down once per fetch cycle")
  public void testDelayTimerDecrementsOncePerCycle() {
    cpu.writeInRegister(0x1, 0x02);
    cpu.decode(0xF115);
    memory.write(0x202, 0x00);
    memory.write(0x203, 0x00);
    cpu.fetchDecodeExecuteCycle();
    cpu.decode(0xF007);
    assertTrue(cpu.readInRegister(0x0) == 0x1);
  }

  @Test
  @DisplayName("FX18 - a one-tick sound starts on one tick and stops on the next")
  public void testSoundTimerStartsAndStopsOnConsecutiveTicks() throws InterruptedException {
    cpu.writeInRegister(0x1, 0x01);
    cpu.decode(0xF118);
    memory.write(0x202, 0x00);
    memory.write(0x203, 0x00);

    cpu.fetchDecodeExecuteCycle();
    assertTrue(soundStarted);
    assertTrue(!soundStopped);

    Thread.sleep(20);
    cpu.fetchDecodeExecuteCycle();
    assertTrue(soundStopped);
  }

  @Test
  @DisplayName("FX18 - a longer sound is started once, not once per tick")
  public void testSoundIsStartedOncePerSound() throws InterruptedException {
    cpu.writeInRegister(0x1, 0x04);
    cpu.decode(0xF118);
    memory.write(0x202, 0x00);
    memory.write(0x203, 0x00);

    cpu.fetchDecodeExecuteCycle();
    Thread.sleep(20);
    cpu.fetchDecodeExecuteCycle();
    Thread.sleep(20);
    cpu.fetchDecodeExecuteCycle();

    assertTrue(soundPlayCount == 1);
    assertTrue(soundStopCount == 0);
  }

  @Test
  @DisplayName("FX0A - waits while no key is pressed, and stores key 0 when it is")
  public void testKeyPressIsAwaitedAndThenStoredInVXWithoutBlocking() {
    this.pressedKey = -1;
    cpu.decode(0xF10A);
    assertTrue(cpu.getProgramCounter() == 0x200);

    this.pressedKey = 0x7;
    cpu.decode(0xF10A);
    assertTrue(cpu.readInRegister(0x1) == 0x7);
    assertTrue(cpu.getProgramCounter() == 0x202);

    this.pressedKey = 0x0;
    cpu.decode(0xF10A);
    assertTrue(cpu.readInRegister(0x1) == 0x0);
    assertTrue(cpu.getProgramCounter() == 0x204);
  }

  @Test
  @DisplayName("step() executes the instruction at the program counter")
  public void stepExecutesInstructionAtProgramCounter() {
    memory.write(0x200, 0x61);
    memory.write(0x201, 0x10);
    cpu.step();
    assertTrue(cpu.readInRegister(0x1) == 0x10);
    assertTrue(cpu.getProgramCounter() == 0x202);
  }

  @Test
  @DisplayName("peekInstruction() describes the next instruction without executing it")
  public void peekInstructionDoesNotExecute() {
    memory.write(0x200, 0x61);
    memory.write(0x201, 0x10);
    Instruction instruction = cpu.peekInstruction();
    assertTrue(instruction.opcode() == 0x6110);
    assertTrue(cpu.getProgramCounter() == 0x200);
    assertTrue(cpu.readInRegister(0x1) == 0x0);
  }

  @Test
  @DisplayName("setProgramCounter() and setIndex() move the debugger cursors")
  public void debuggerCanSetPcAndIndex() {
    cpu.setProgramCounter(0x400);
    assertTrue(cpu.getProgramCounter() == 0x400);
    cpu.setIndex(0x123);
    assertTrue(cpu.getIndex() == 0x123);
  }

  @Test
  @DisplayName("readMemory()/writeMemory() expose memory without running code")
  public void debuggerCanReadAndWriteMemory() {
    cpu.writeMemory(0x300, 0xAB);
    assertTrue(cpu.readMemory(0x300) == 0xAB);
    assertTrue(cpu.readMemory(-1) == 0x0);
    assertTrue(cpu.readMemory(0x1000) == 0x0);
    cpu.writeMemory(0x1000, 0x01); // out-of-bounds writes are ignored
    assertTrue(cpu.readMemory(0xFFF) == 0x0);
  }

  @Test
  @DisplayName("getRegistersSnapshot() returns a defensive copy of the registers")
  public void debuggerGetsRegisterSnapshot() {
    cpu.writeInRegister(0x3, 0x2A);
    int[] snapshot = cpu.getRegistersSnapshot();
    assertTrue(snapshot[0x3] == 0x2A);
    snapshot[0x3] = 0x00; // mutating the copy must not affect the CPU
    assertTrue(cpu.readInRegister(0x3) == 0x2A);
  }

  @Test
  @DisplayName("breakpoints are matched against the program counter")
  public void debuggerBreakpoints() {
    cpu.setProgramCounter(0x300);
    assertTrue(!cpu.isBreakpointHit());
    cpu.addBreakpoint(0x300);
    assertTrue(cpu.isBreakpointHit());
    cpu.setProgramCounter(0x400);
    assertTrue(!cpu.isBreakpointHit());
    cpu.addBreakpoint(0x500);
    assertTrue(cpu.hasBreakpoint(0x500));
    cpu.removeBreakpoint(0x300);
    cpu.setProgramCounter(0x300);
    assertTrue(!cpu.isBreakpointHit());
    cpu.addBreakpoint(0x300);
    cpu.clearBreakpoints();
    assertTrue(!cpu.hasBreakpoint(0x300));
  }

  @Test
  @DisplayName("a breakpoint pauses once per arrival, so Run can leave it")
  public void breakpointPausesOncePerArrival() {
    cpu.setProgramCounter(0x300);
    cpu.addBreakpoint(0x300);
    assertTrue(cpu.shouldPauseNow());
    assertTrue(!cpu.shouldPauseNow());
    cpu.setProgramCounter(0x302);
    assertTrue(!cpu.shouldPauseNow());
    cpu.setProgramCounter(0x300);
    assertTrue(cpu.shouldPauseNow());
  }

  @Test
  @DisplayName("with no breakpoint set the emulator never pauses")
  public void noBreakpointNeverPauses() {
    cpu.setProgramCounter(0x300);
    assertTrue(!cpu.shouldPauseNow());
    cpu.setProgramCounter(0x302);
    assertTrue(!cpu.shouldPauseNow());
  }

  @Test
  @DisplayName("pause()/resume()/isPaused() control the debugger state")
  public void debuggerPauseAndResume() {
    assertTrue(!cpu.isPaused());
    cpu.pause();
    assertTrue(cpu.isPaused());
    cpu.resume();
    assertTrue(!cpu.isPaused());
  }

  @Test
  @DisplayName("the delay and sound timers are readable through the debug API")
  public void debuggerReadsTimers() {
    cpu.writeInRegister(0x1, 0x0A);
    cpu.decode(0xF115);
    assertTrue(cpu.getDelayTimer() == 0x0A);
    cpu.writeInRegister(0x2, 0x0B);
    cpu.decode(0xF218);
    assertTrue(cpu.getSoundTimer() == 0x0B);
  }

  @Test
  @DisplayName("an unknown opcode advances the program counter without side effects")
  public void unknownOpcodeAdvancesProgramCounter() {
    cpu.decode(0x8128);
    assertTrue(cpu.getProgramCounter() == 0x202);
    assertTrue(cpu.readInRegister(0x1) == 0x0);
  }

  @Test
  @DisplayName("the call stack snapshot goes bottom to top")
  public void debuggerReadsCallStackBottomToTop() {
    cpu.pushCallFrame(0x200);
    cpu.pushCallFrame(0x300);
    int[] snapshot = cpu.getCallStackSnapshot();
    assertTrue(snapshot.length == 2);
    assertTrue(snapshot[0] == 0x200);
    assertTrue(snapshot[1] == 0x300);
    assertTrue(cpu.getStack().stackSize() == 2);
  }

  @Test
  @DisplayName("call frames pop in reverse order of pushing")
  public void callFramesPopInReverseOrder() {
    cpu.pushCallFrame(0x200);
    cpu.pushCallFrame(0x300);
    assertTrue(cpu.popCallFrame() == 0x300);
    assertTrue(cpu.popCallFrame() == 0x200);
    assertTrue(cpu.getCallStackSnapshot().length == 0);
  }

  @Test
  @DisplayName("clearCallStack() empties the stack that the debugger reset relies on")
  public void debuggerResetEmptiesTheCallStack() {
    cpu.pushCallFrame(0x200);
    cpu.pushCallFrame(0x300);
    cpu.clearCallStack();
    assertTrue(cpu.getCallStackSnapshot().length == 0);
    assertTrue(cpu.getStack().stackSize() == 0);
  }

  @Test
  @DisplayName("the stack listener reports pushes and pops with their addresses")
  public void stackListenerReportsPushesAndPops() {
    final int[] pushedAddress = {-1};
    final int[] poppedAddress = {-1};
    cpu.setStackListener(
        new CPU.StackListener() {
          @Override
          public void pushed(int callAddress) {
            pushedAddress[0] = callAddress;
          }

          @Override
          public void popped(int callSite) {
            poppedAddress[0] = callSite;
          }
        });
    cpu.pushCallFrame(0x2A4);
    assertTrue(pushedAddress[0] == 0x2A4);
    cpu.popCallFrame();
    assertTrue(poppedAddress[0] == 0x2A4);
  }

  @Test
  @DisplayName("a CALL on a full stack reports overflow and pushes nothing")
  public void stackListenerReportsOverflow() {
    final int[] overflows = {0};
    cpu.setStackListener(
        new CPU.StackListener() {
          @Override
          public void overflow() {
            overflows[0]++;
          }
        });
    for (int frame = 0; frame < 16; frame++) {
      cpu.pushCallFrame(0x200 + frame);
    }
    assertTrue(cpu.getCallStackSnapshot().length == 16);
    cpu.pushCallFrame(0x300);
    assertTrue(overflows[0] == 1);
    assertTrue(cpu.getCallStackSnapshot().length == 16);
  }

  @Test
  @DisplayName("a RET on an empty stack reports underflow and yields zero")
  public void stackListenerReportsUnderflow() {
    final int[] underflows = {0};
    cpu.setStackListener(
        new CPU.StackListener() {
          @Override
          public void underflow() {
            underflows[0]++;
          }
        });
    assertTrue(cpu.popCallFrame() == 0x0);
    assertTrue(underflows[0] == 1);
  }

  @Test
  @DisplayName("CALL then RET resumes two bytes after the call site")
  public void callAndRetRoundTrip() {
    memory.write(0x200, 0x23);
    memory.write(0x201, 0x00);
    memory.write(0x300, 0x00);
    memory.write(0x301, 0xEE);

    cpu.step();
    assertTrue(cpu.getProgramCounter() == 0x300);
    int[] snapshot = cpu.getCallStackSnapshot();
    assertTrue(snapshot.length == 1);
    assertTrue(snapshot[0] == 0x200);

    cpu.step();
    assertTrue(cpu.getProgramCounter() == 0x202);
    assertTrue(cpu.getCallStackSnapshot().length == 0);
  }
}
