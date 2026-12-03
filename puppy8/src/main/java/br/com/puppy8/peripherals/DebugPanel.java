package br.com.puppy8.peripherals;

import br.com.puppy8.core.CPU;
import br.com.puppy8.core.Instruction;
import br.com.puppy8.core.Stack;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Debugger strip shown at the bottom of the emulator window when {@code -Dpuppy8.debug=true}. Shows
 * registers, the call stack as a 16-line text list (one line per CHIP-8 stack slot, innermost
 * first), and the code around the program counter, with run / pause / step / reset and breakpoint
 * control. It only drives a paused CPU (never steps while the emulator thread is running).
 *
 * <p>The memory view follows the index register, and the Beep button checks the audio output.
 */
public final class DebugPanel extends JPanel {

  private static final Font MONOSPACED = new Font(Font.MONOSPACED, Font.PLAIN, 12);
  private static final int CODE_LINES = 26;
  private static final int MEMORY_ROWS = 16;
  private static final int MEMORY_BYTES_PER_ROW = 8;

  private CPU cpu;
  private int highlightAddress = -1;
  private final DefaultListModel<String> codeModel = new DefaultListModel<>();
  private final List<Integer> codeAddresses = new ArrayList<>();
  private final DefaultListModel<String> stackModel = new DefaultListModel<>();
  private final DefaultListModel<String> memoryModel = new DefaultListModel<>();
  private javax.swing.border.TitledBorder memoryBorder;
  private final JTextArea stateArea = new JTextArea();
  private final JTextField breakpointField = new JTextField(6);
  private final JButton stepButton = new JButton("Step");
  private final JButton beepButton = new JButton("Beep");
  private final Timer refreshTimer;
  private volatile Runnable soundTester;
  private volatile String stackEvent = "";
  private volatile boolean stackOverflow;
  private volatile boolean stackUnderflow;
  private volatile boolean audioAvailable = true;

  public DebugPanel() {
    super(new BorderLayout());
    initStackModel();
    initMemoryModel();
    add(createControls(), BorderLayout.NORTH);
    add(createCenter(), BorderLayout.CENTER);

    stateArea.setEditable(false);
    stateArea.setFont(MONOSPACED);

    refreshTimer = new Timer(100, e -> refresh());
  }

  /** Reports whether the emulator got an audio output channel; shown in the state area. */
  public void setAudioAvailable(boolean audioAvailable) {
    this.audioAvailable = audioAvailable;
    beepButton.setEnabled(audioAvailable && soundTester != null);
  }

  /**
   * Supplies the "Beep" action. The panel does not know the sound peripheral: it asks whoever wired
   * it to play a short tone, so a missing output line is reported rather than clicked into silence.
   */
  public void setSoundTester(Runnable soundTester) {
    this.soundTester = soundTester;
    beepButton.setEnabled(audioAvailable && soundTester != null);
  }

  public void setCpu(CPU cpu) {
    this.cpu = cpu;
    cpu.setStackListener(
        new CPU.StackListener() {
          @Override
          public void pushed(int callAddress) {
            SwingUtilities.invokeLater(
                () -> {
                  stackEvent = String.format("CALL @0x%03X pushed", callAddress & 0x0FFF);
                  refresh();
                });
          }

          @Override
          public void popped(int callSite) {
            SwingUtilities.invokeLater(
                () -> {
                  stackEvent = String.format("RET ->0x%03X popped", (callSite + 2) & 0x0FFF);
                  refresh();
                });
          }

          @Override
          public void overflow() {
            SwingUtilities.invokeLater(
                () -> {
                  stackOverflow = true;
                  refresh();
                });
          }

          @Override
          public void underflow() {
            SwingUtilities.invokeLater(
                () -> {
                  stackUnderflow = true;
                  refresh();
                });
          }
        });
    refreshTimer.start();
    refresh();
  }

  private void initStackModel() {
    for (int slot = 1; slot <= Stack.STACK_SIZE16; slot++) {
      stackModel.addElement(placeholder(slot));
    }
  }

  private static String placeholder(int slot) {
    return String.format("%02d  --", slot);
  }

  private void initMemoryModel() {
    for (int row = 0; row < MEMORY_ROWS; row++) {
      memoryModel.addElement("");
    }
  }

  private JPanel createControls() {
    JPanel controls = new JPanel();

    JButton runButton = new JButton("Run");
    runButton.addActionListener(e -> run());

    JButton pauseButton = new JButton("Pause");
    pauseButton.addActionListener(e -> pause());

    stepButton.addActionListener(e -> step());

    JButton resetButton = new JButton("Reset");
    resetButton.addActionListener(e -> reset());

    JButton addBreakpointButton = new JButton("Add BP");
    addBreakpointButton.addActionListener(e -> addBreakpoint());

    JButton removeBreakpointButton = new JButton("Remove BP");
    removeBreakpointButton.addActionListener(e -> removeBreakpoint());

    JButton clearBreakpointsButton = new JButton("Clear BP");
    clearBreakpointsButton.addActionListener(e -> clearBreakpoints());

    // Stays disabled until the controller supplies the action and reports a working output line.
    beepButton.setEnabled(false);
    beepButton.setToolTipText("Play a short tone to check that audio reaches the speakers");
    beepButton.addActionListener(
        e -> {
          Runnable tester = soundTester;
          if (tester != null) {
            tester.run();
          }
        });

    controls.add(runButton);
    controls.add(pauseButton);
    controls.add(stepButton);
    controls.add(resetButton);
    controls.add(new JLabel("BP:"));
    controls.add(breakpointField);
    controls.add(addBreakpointButton);
    controls.add(removeBreakpointButton);
    controls.add(clearBreakpointsButton);
    controls.add(beepButton);
    return controls;
  }

  private JSplitPane createCenter() {
    stateArea.setRows(14);
    stateArea.setColumns(32);

    JScrollPane stateScroll = new JScrollPane(stateArea);
    stateScroll.setPreferredSize(new Dimension(320, 400));

    JList<String> memoryList = new JList<>(memoryModel);
    memoryList.setFont(MONOSPACED);
    memoryList.setVisibleRowCount(MEMORY_ROWS);
    memoryList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    memoryList.setBorder(null);

    JScrollPane memoryScroll = new JScrollPane(memoryList);
    memoryScroll.setPreferredSize(new Dimension(320, 200));
    memoryBorder = javax.swing.BorderFactory.createTitledBorder("Memory at I");
    memoryScroll.setBorder(memoryBorder);

    JSplitPane stateAndMemory =
        new JSplitPane(JSplitPane.VERTICAL_SPLIT, stateScroll, memoryScroll);
    stateAndMemory.setResizeWeight(0.62);
    stateAndMemory.setContinuousLayout(true);

    JList<String> stackList = new JList<>(stackModel);
    stackList.setFont(MONOSPACED);
    stackList.setVisibleRowCount(Stack.STACK_SIZE16);
    stackList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    stackList.setBorder(null);

    JScrollPane stackScroll = new JScrollPane(stackList);
    stackScroll.setPreferredSize(new Dimension(360, 400));
    stackScroll.setBorder(
        javax.swing.BorderFactory.createTitledBorder(
            "Call stack (16 frames, innermost first, call>target)"));

    JList<String> codeList = new JList<>(codeModel);
    codeList.setFont(MONOSPACED);
    codeList.setVisibleRowCount(22);
    codeList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    codeList.addMouseListener(
        new MouseAdapter() {
          @Override
          public void mouseClicked(MouseEvent e) {
            int index = codeList.getSelectedIndex();
            if (index >= 0 && index < codeAddresses.size() && cpu != null && cpu.isPaused()) {
              cpu.setProgramCounter(codeAddresses.get(index));
            }
          }
        });

    JScrollPane codeScroll = new JScrollPane(codeList);
    codeScroll.setPreferredSize(new Dimension(520, 400));
    codeScroll.setBorder(
        javax.swing.BorderFactory.createTitledBorder(
            "Code (click while paused = set PC, \u25CF current CALL, \u25AA breakpoint)"));

    JSplitPane stackAndCode = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, stackScroll, codeScroll);
    stackAndCode.setResizeWeight(0.35);

    JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, stateAndMemory, stackAndCode);
    split.setResizeWeight(0.28);
    split.setDividerLocation(320);
    return split;
  }

  private void run() {
    if (cpu != null) {
      cpu.resume();
      refresh();
    }
  }

  private void pause() {
    if (cpu != null) {
      cpu.pause();
      refresh();
    }
  }

  private void step() {
    if (cpu != null && cpu.isPaused()) {
      cpu.step();
      refresh();
    }
  }

  private void reset() {
    if (cpu == null) return;
    cpu.pause();
    cpu.setProgramCounter(0x200);
    cpu.setIndex(0x0);
    cpu.setDelayTimer(0);
    cpu.setSoundTimer(0);
    cpu.clearCallStack();
    for (int i = 0; i < 0x10; i++) {
      cpu.writeInRegister(i, 0x0);
    }
    cpu.clearDisplay();
    cpu.repaintDisplay();
    highlightAddress = -1;
    refresh();
  }

  private void addBreakpoint() {
    if (cpu == null) return;
    int address = parseAddress(breakpointField.getText());
    if (address < 0) return;
    cpu.addBreakpoint(address);
    breakpointField.setText("");
  }

  private void removeBreakpoint() {
    if (cpu == null) return;
    int address = parseAddress(breakpointField.getText());
    if (address < 0) return;
    cpu.removeBreakpoint(address);
    breakpointField.setText("");
  }

  private void clearBreakpoints() {
    if (cpu == null) return;
    cpu.clearBreakpoints();
  }

  /**
   * Reads an address from the field, or -1 when the text is not one. Addresses are hexadecimal by
   * convention, so there is no decimal fallback: base 16 accepts every string base 10 would.
   */
  private static int parseAddress(String text) {
    String trimmed = text.trim();
    if (trimmed.isEmpty()) return -1;
    try {
      return Integer.parseInt(trimmed, 16);
    } catch (NumberFormatException e) {
      return -1;
    }
  }

  private void refresh() {
    if (cpu == null) return;

    StringBuilder state = new StringBuilder();
    state.append(
        String.format(
            "PC: %03X   I: %03X   DT: %d   ST: %d   %s%s%n",
            cpu.getProgramCounter() & 0x0FFF,
            cpu.getIndex() & 0x0FFF,
            cpu.getDelayTimer(),
            cpu.getSoundTimer(),
            cpu.isPaused() ? "paused" : "running",
            audioAvailable ? "" : "   audio: unavailable"));

    state.append(
        String.format(
            "Call stack depth: %d / %d%s%n",
            cpu.getStack().stackSize(),
            Stack.STACK_SIZE16,
            stackEvent.isEmpty() ? "" : "  " + stackEvent));
    if (stackOverflow) {
      state.append("! CALL on a full stack\n");
    }
    if (stackUnderflow) {
      state.append("! RET on an empty stack\n");
    }
    int[] breakpoints = cpu.getBreakpoints();
    state.append("Breakpoints:");
    if (breakpoints.length == 0) {
      state.append(" none");
    } else {
      for (int address : breakpoints) {
        state.append(String.format(" %03X", address & 0x0FFF));
      }
    }
    state.append("\n\n");

    // One snapshot rather than sixteen reads, so the emulator thread cannot change a register
    // halfway through the column and show a state that never existed.
    int[] registers = cpu.getRegistersSnapshot();
    for (int row = 0; row < 8; row++) {
      state.append(String.format("V%X %02X   ", row, registers[row]));
      state.append(String.format("V%X %02X%n", row + 8, registers[row + 8]));
    }
    stateArea.setText(state.toString());

    updateStackList();
    updateCodeList();
    updateMemoryList();
    stackEvent = "";
    stackOverflow = false;
    stackUnderflow = false;
    stepButton.setEnabled(cpu.isPaused());
  }

  private void updateStackList() {
    int[] snapshot = cpu.getCallStackSnapshot();
    int depth = snapshot.length;

    for (int row = 0; row < Stack.STACK_SIZE16; row++) {
      String value;
      if (row < depth) {
        int callAddress = snapshot[depth - 1 - row];
        int returnAddress = (callAddress + 2) & 0x0FFF;
        int target = Instruction.decode(readWord(callAddress)).opcode() & 0x0FFF;
        Instruction next = Instruction.decode(readWord(returnAddress));
        value =
            String.format(
                "%02d  %03X>%03X  ret %03X  %s",
                row + 1, callAddress, target, returnAddress, next.mnemonic());
      } else {
        value = placeholder(row + 1);
      }
      if (!value.equals(stackModel.get(row))) {
        stackModel.set(row, value);
      }
    }

    highlightAddress = depth > 0 ? snapshot[depth - 1] : -1;
  }

  private void updateCodeList() {
    codeModel.clear();
    codeAddresses.clear();
    int pc = cpu.getProgramCounter();
    for (int line = 0; line < CODE_LINES; line++) {
      int address = (pc + line * 2) & 0x0FFF;
      codeAddresses.add(address);
      Instruction instruction = Instruction.decode(readWord(address));
      String current = address == highlightAddress ? "\u25CF" : " ";
      String breakpoint = cpu.hasBreakpoint(address) ? "\u25AA" : " ";
      codeModel.addElement(current + breakpoint + " " + instruction.formatLine(address));
    }
  }

  private void updateMemoryList() {
    int base = cpu.getIndex() & 0x0FFF & ~(MEMORY_BYTES_PER_ROW - 1);
    if (memoryBorder != null) {
      memoryBorder.setTitle(
          String.format(
              "Memory at I (%03X), %d rows of %d", base, MEMORY_ROWS, MEMORY_BYTES_PER_ROW));
    }
    for (int row = 0; row < MEMORY_ROWS; row++) {
      int address = (base + row * MEMORY_BYTES_PER_ROW) & 0x0FFF;
      StringBuilder line = new StringBuilder(String.format("%03X ", address));
      for (int offset = 0; offset < MEMORY_BYTES_PER_ROW; offset++) {
        line.append(String.format("%02X ", cpu.readMemory((address + offset) & 0x0FFF)));
      }
      String value = line.toString().trim();
      if (!value.equals(memoryModel.get(row))) {
        memoryModel.set(row, value);
      }
    }
  }

  private int readWord(int address) {
    int high = cpu.readMemory(address);
    int low = cpu.readMemory(address + 1);
    return (high << 8) | low;
  }
}
