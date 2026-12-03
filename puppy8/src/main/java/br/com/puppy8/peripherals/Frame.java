package br.com.puppy8.peripherals;

import br.com.puppy8.EmulatorController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.KeyboardFocusManager;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.text.JTextComponent;

public class Frame extends JFrame {
  // Window chrome: the title bar and border, since the display itself is 320 tall.
  private static final int CHROME_ALLOWANCE = 30;
  private static final int DEBUG_WIDTH = 1000;
  private static final int DEBUG_STRIP_HEIGHT = 420;
  private static final int MIN_DEBUG_HEIGHT = 240;
  private static final int DIVIDER_ALLOWANCE = 40;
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

    setPreferredSize(new Dimension(Panel.WIDTH_PIXELS, Panel.HEIGHT_PIXELS + CHROME_ALLOWANCE));

    setLayout(new BorderLayout());

    setTitle(NAME);
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setResizable(false);
    setFocusable(true);

    if (this.panel != null && this.hexadecimaKeypad != null) {
      installKeypad(this.hexadecimaKeypad);

      JSplitPane strip = null;
      if (debugMode) {
        debugPanel = new DebugPanel();
        // The display is drawn at a fixed scale, so it clips rather than shrinks: both panes get a
        // floor, and the strip absorbs every resize so the game keeps its 640x320.
        debugPanel.setMinimumSize(new Dimension(Panel.WIDTH_PIXELS, MIN_DEBUG_HEIGHT));
        strip = new JSplitPane(JSplitPane.VERTICAL_SPLIT, centeredDisplay(), debugPanel);
        strip.setResizeWeight(1.0);
        strip.setContinuousLayout(true);
        add(strip, BorderLayout.CENTER);
        setPreferredSize(
            new Dimension(
                DEBUG_WIDTH, Panel.HEIGHT_PIXELS + CHROME_ALLOWANCE + DEBUG_STRIP_HEIGHT));
        setMinimumSize(
            new Dimension(
                Panel.WIDTH_PIXELS, Panel.HEIGHT_PIXELS + MIN_DEBUG_HEIGHT + DIVIDER_ALLOWANCE));
        setResizable(true);
      } else {
        add(this.panel, BorderLayout.CENTER);
      }

      // An unpacked frame is sized by the window manager; the divider needs the pack first.
      pack();
      if (strip != null) {
        strip.setDividerLocation(Panel.HEIGHT_PIXELS);
      }
    }
  }

  // Routed globally: the strip's lists and buttons steal focus; text fields are skipped.
  private void installKeypad(KeyListener keypad) {
    KeyboardFocusManager focusManager = KeyboardFocusManager.getCurrentKeyboardFocusManager();
    focusManager.addKeyEventDispatcher(
        event -> {
          if (focusManager.getFocusOwner() instanceof JTextComponent) {
            return false;
          }
          if (event.getID() == KeyEvent.KEY_PRESSED) {
            keypad.keyPressed(event);
          } else if (event.getID() == KeyEvent.KEY_RELEASED) {
            keypad.keyReleased(event);
          }
          return false;
        });
  }

  /** The display keeps its own size; the room left over around it is painted like the display. */
  private JPanel centeredDisplay() {
    JPanel holder = new JPanel(new GridBagLayout());
    holder.setBackground(Color.BLACK);
    holder.add(this.panel);
    return holder;
  }

  public void runner() {
    emulatorController.setRunner(this, "");
  }

  public DebugPanel getDebugPanel() {
    return debugPanel;
  }
}
