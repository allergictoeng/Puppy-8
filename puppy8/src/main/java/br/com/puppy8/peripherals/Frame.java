package br.com.puppy8.peripherals;

import br.com.puppy8.EmulatorController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.KeyListener;
import javax.swing.JFrame;
import javax.swing.JSplitPane;

public class Frame extends JFrame {
  private static final int WIDTH = 640;
  private static final int HEIGHT = 350;
  private static final int DEBUG_WIDTH = 1000;
  private static final int DEBUG_STRIP_HEIGHT = 420;
  private static final String NAME = "Puppy-8";
  private final boolean debugMode;
  private Panel panel;
  private DebugPanel debugPanel;
  private EmulatorController emulatorController;
  private KeyListener hexadecimaKeypad;

  public Frame(EmulatorController emulatorController) {
    this.emulatorController = emulatorController;
    this.debugMode = Boolean.getBoolean("puppy8.debug");
  }

  public void setup(Panel panel, KeyListener hexadecimaKeypad) {
    this.panel = panel;
    this.hexadecimaKeypad = hexadecimaKeypad;

    setPreferredSize(new Dimension(WIDTH, HEIGHT));

    setLayout(new BorderLayout());

    pack();

    setTitle(NAME);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setResizable(false);
    setFocusable(true);

    if (this.panel != null && this.hexadecimaKeypad != null) {
      addKeyListener(this.hexadecimaKeypad);

      if (debugMode) {
        debugPanel = new DebugPanel();
        JSplitPane verticalSplit =
            new JSplitPane(JSplitPane.VERTICAL_SPLIT, this.panel, debugPanel);
        verticalSplit.setResizeWeight(0.5);
        verticalSplit.setContinuousLayout(true);
        verticalSplit.setDividerLocation(0.45);
        add(verticalSplit, BorderLayout.CENTER);
        setPreferredSize(new Dimension(DEBUG_WIDTH, HEIGHT + DEBUG_STRIP_HEIGHT));
        setMinimumSize(new Dimension(640, HEIGHT + 300));
        setResizable(true);
        pack();
      } else {
        add(this.panel, BorderLayout.CENTER);
      }
    }
  }

  public void runner() {
    emulatorController.setRunner(this, "");
  }

  public DebugPanel getDebugPanel() {
    return debugPanel;
  }
}
