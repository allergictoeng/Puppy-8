package br.com.puppy8;

import br.com.puppy8.peripherals.Frame;
import br.com.puppy8.utils.Program;
import javax.swing.Timer;

public class EmulatorController {

  private static final int BEEP_MILLIS = 500;

  private Emulator emulator;
  private static EmulatorController emulatorController;
  private static Program program;

  public EmulatorController() {}

  public static EmulatorController getInstance(Program program) {
    if (emulatorController == null) {
      EmulatorController.program = program;
      emulatorController = new EmulatorController();
      Frame frame = new Frame(emulatorController);
      frame.setup(null, null);
      frame.setVisible(true);
      frame.runner();
    }
    return emulatorController;
  }

  public void setRunner(Frame frame, String filepath) {
    if (emulator != null && emulator instanceof Emulator) stopRunner();
    emulator = new Emulator(frame, EmulatorController.program);
    if (frame.getDebugPanel() != null) {
      Emulator started = emulator;
      frame.getDebugPanel().setCpu(emulator.getCpu());
      frame.getDebugPanel().setAudioAvailable(emulator.isAudioAvailable());
      frame.getDebugPanel().setSoundTester(() -> playTestTone(started));
    }
    emulator.start();
  }

  /** Plays a short tone so the debugger's Beep button can prove audio reaches the speakers. */
  private static void playTestTone(Emulator target) {
    target.playSound();
    Timer stop = new Timer(BEEP_MILLIS, e -> target.stopSound());
    stop.setRepeats(false);
    stop.start();
  }

  private void stopRunner() {
    emulator.stopEmulation();
    emulator = null;
  }
}
