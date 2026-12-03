package br.com.puppy8.core;

import br.com.puppy8.peripherals.Peripherals;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

public class CPU {

  private static final Logger LOGGER = Logger.getLogger(CPU.class.getName());

  private static final int REGISTERS_8BIT_SIZE16 = 0x10;

  private Peripherals peripherals;
  private Memory memory;
  private Stack stack;
  private int programCounter;

  private int opcode;
  private int index;
  private int soundTimers;
  private int delay;
  private long nextTimer;
  private int[] registers;

  private final Set<Integer> breakpoints = new HashSet<>();
  private volatile boolean paused;
  private boolean sounding;
  private int stoppedAt = -1;

  public int getProgramCounter() {
    return programCounter;
  }

  public void setProgramCounter(int address) {
    this.programCounter = address;
  }

  public void setIndex(int value) {
    this.index = value;
  }

  public int[] getRegistersSnapshot() {
    return registers.clone();
  }

  public int readMemory(int address) {
    if (address < 0 || address >= memory.size()) return 0;
    return memory.read(address);
  }

  public void writeMemory(int address, int value) {
    if (address < 0 || address >= memory.size()) return;
    memory.write(address, value);
  }

  public void clearDisplay() {
    this.peripherals.clearScreen();
  }

  public void repaintDisplay() {
    this.peripherals.repaintScreen();
  }

  public int readPixel(int position) {
    return this.peripherals.readPixelValue(position);
  }

  public void writePixel(int position, int value) {
    this.peripherals.writePixelValue(position, value);
  }

  public int getKeyPressed() {
    return this.peripherals.getKeyPressed();
  }

  public int getDelayTimer() {
    return this.delay;
  }

  public void setDelayTimer(int value) {
    this.delay = value;
  }

  public int getSoundTimer() {
    return this.soundTimers;
  }

  public void setSoundTimer(int value) {
    this.soundTimers = value;
  }

  public void addBreakpoint(int address) {
    breakpoints.add(address);
  }

  public void removeBreakpoint(int address) {
    breakpoints.remove(address);
  }

  public void clearBreakpoints() {
    breakpoints.clear();
  }

  public boolean hasBreakpoint(int address) {
    return breakpoints.contains(address);
  }

  public boolean isBreakpointHit() {
    return breakpoints.contains(this.programCounter);
  }

  /** Whether the emulator should pause now: a breakpoint stops once per arrival, not forever. */
  public boolean shouldPauseNow() {
    if (this.programCounter == stoppedAt) {
      stoppedAt = -1;
      return false;
    }
    boolean hit = isBreakpointHit();
    stoppedAt = hit ? this.programCounter : -1;
    return hit;
  }

  public void pause() {
    this.paused = true;
  }

  public void resume() {
    this.paused = false;
  }

  public boolean isPaused() {
    return this.paused;
  }

  public Stack getStack() {
    return stack;
  }

  /** Observes call/return stack changes. */
  public interface StackListener {
    default void pushed(int callAddress) {}

    default void popped(int returnAddress) {}

    default void overflow() {}

    default void underflow() {}
  }

  private volatile StackListener stackListener;

  public void setStackListener(StackListener listener) {
    this.stackListener = listener;
  }

  public void pushCallFrame(int callAddress) {
    StackListener listener = this.stackListener;
    if (this.stack.isFull()) {
      if (listener != null) listener.overflow();
      return;
    }
    this.stack.push(callAddress);
    if (listener != null) listener.pushed(callAddress);
  }

  public int popCallFrame() {
    StackListener listener = this.stackListener;
    if (this.stack.stackSize() == 0) {
      if (listener != null) listener.underflow();
      return this.stack.pop();
    }
    int returnAddress = this.stack.pop();
    if (listener != null) listener.popped(returnAddress);
    return returnAddress;
  }

  public int[] getCallStackSnapshot() {
    return this.stack.snapshot();
  }

  public void clearCallStack() {
    this.stack.clearEntries();
  }

  public int readInRegister(int registerV) {
    return (registers[registerV] & 0xFF);
  }

  public void writeInRegister(int registerV, int data) {
    registers[registerV] = (data & 0xFF);
  }

  public void printRegisters() {
    if (LOGGER.isLoggable(Level.INFO)) {
      LOGGER.info(Arrays.toString(registers));
    }
  }

  public void printPC() {
    if (LOGGER.isLoggable(Level.INFO)) {
      LOGGER.info("pc: " + this.programCounter);
    }
  }

  public void printIndex() {
    if (LOGGER.isLoggable(Level.INFO)) {
      LOGGER.info("Index: " + this.index);
    }
  }

  public void printStack() {
    this.stack.print();
  }

  public int getIndex() {
    return this.index;
  }

  public void printFullMemory() {
    memory.printFullMemory();
  }

  public CPU(Memory memory, Peripherals peripherals) {
    this.memory = memory;
    this.programCounter = 0x200;
    this.peripherals = peripherals;
    this.stack = new Stack(Stack.STACK_SIZE16);
    this.registers = new int[REGISTERS_8BIT_SIZE16];
    this.index = 0;
    this.delay = 0;
    this.soundTimers = 0;
    this.nextTimer = 0;
  }

  public void fetchDecodeExecuteCycle() {
    int address = this.programCounter;
    int instruction = ((memory.read(address) << 8) | memory.read(address + 1));

    long time = System.currentTimeMillis();

    if (time > this.nextTimer) {
      decrementTimers();
      this.nextTimer = time + (1000 / 60);
    }
    decode(instruction);
  }

  private void decrementTimers() {
    if (delay > 0) {
      delay--;
    }

    if (soundTimers > 0) {
      if (!sounding) {
        this.peripherals.playSound();
        sounding = true;
      }
      soundTimers--;
    } else if (sounding) {
      this.peripherals.stopSound();
      sounding = false;
    }
  }

  private int readWord(int address) {
    return ((memory.read(address) << 8) | memory.read(address + 1));
  }

  public void step() {
    execute(readWord(this.programCounter));
  }

  public Instruction peekInstruction() {
    return Instruction.decode(readWord(this.programCounter));
  }

  public void decode(int opcode) {
    execute(opcode);
  }

  private void execute(int opcode) {
    this.opcode = opcode;
    Instruction.decode(opcode).execute(this);
  }

  void handleUnknownInstruction() {
    if (LOGGER.isLoggable(Level.WARNING)) {
      LOGGER.warning("Opcode " + this.opcode + " not implemented; skipping");
    }
    this.programCounter += 2;
  }
}
