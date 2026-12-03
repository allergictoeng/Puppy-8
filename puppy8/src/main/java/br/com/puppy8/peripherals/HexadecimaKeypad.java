package br.com.puppy8.peripherals;

import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

/**
 * The CHIP-8 hex keypad on a QWERTY keyboard, in the layout every ROM assumes:
 *
 * <pre>
 * 1 2 3 4      1 2 3 C
 * Q W E R  -&gt;  4 5 6 D
 * A S D F      7 8 9 E
 * Z X C V      A 0 B F
 * </pre>
 */
public class HexadecimaKeypad extends KeyAdapter {

  /** Reported while nothing is held, so that key 0 stays reachable. */
  public static final int NO_KEY = -1;

  private static final int[] HEXA_KEYS = {
    KeyEvent.VK_1,
    KeyEvent.VK_2,
    KeyEvent.VK_3,
    KeyEvent.VK_4,
    KeyEvent.VK_Q,
    KeyEvent.VK_W,
    KeyEvent.VK_E,
    KeyEvent.VK_R,
    KeyEvent.VK_A,
    KeyEvent.VK_S,
    KeyEvent.VK_D,
    KeyEvent.VK_F,
    KeyEvent.VK_Z,
    KeyEvent.VK_X,
    KeyEvent.VK_C,
    KeyEvent.VK_V,
  };

  private static final int[] KEYPAD_VALUES = {
    0x1, 0x2, 0x3, 0xC, 0x4, 0x5, 0x6, 0xD, 0x7, 0x8, 0x9, 0xE, 0xA, 0x0, 0xB, 0xF,
  };

  private int pressed;

  public HexadecimaKeypad() {
    this.pressed = NO_KEY;
  }

  @Override
  public void keyPressed(KeyEvent keyEvent) {
    this.pressed = key(keyEvent.getKeyCode());
  }

  @Override
  public void keyReleased(KeyEvent keyEvent) {
    this.pressed = NO_KEY;
  }

  public int getKeyPressed() {
    return this.pressed;
  }

  private int key(int key) {
    for (int i = 0; i < HEXA_KEYS.length; i++) {
      if (HEXA_KEYS[i] == key) {
        return KEYPAD_VALUES[i];
      }
    }
    return NO_KEY;
  }
}
