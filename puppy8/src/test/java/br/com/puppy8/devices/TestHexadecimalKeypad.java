package br.com.puppy8.devices;

import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.puppy8.peripherals.HexadecimaKeypad;
import java.awt.Canvas;
import java.awt.Component;
import java.awt.event.KeyEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

public class TestHexadecimalKeypad {

  private HexadecimaKeypad keypad;
  private Component component;

  @BeforeEach
  public void create() {
    keypad = new HexadecimaKeypad();
    component = new Canvas();
  }

  private KeyEvent keyEvent(int id, int keyCode) {
    return new KeyEvent(component, id, System.currentTimeMillis(), 0, keyCode);
  }

  @Test
  @DisplayName("A fresh keypad reports that no key is held")
  public void testStartsWithNoKeyPressed() {
    assertTrue(keypad.getKeyPressed() == HexadecimaKeypad.NO_KEY);
  }

  @ParameterizedTest(name = "physical {2} maps to keypad value {1}")
  @CsvSource({
    // 1 2 3 C
    "49, 1, 1",
    "50, 2, 2",
    "51, 3, 3",
    "52, 12, 4",
    // 4 5 6 D
    "81, 4, Q",
    "87, 5, W",
    "69, 6, E",
    "82, 13, R",
    // 7 8 9 E
    "65, 7, A",
    "83, 8, S",
    "68, 9, D",
    "70, 14, F",
    // A 0 B F
    "90, 10, Z",
    "88, 0, X",
    "67, 11, C",
    "86, 15, V"
  })
  @DisplayName("Physical keys send the value the canonical CHIP-8 layout prints on them")
  public void testKeyPressedMapping(int keyCode, int expectedValue, String physical) {
    keypad.keyPressed(keyEvent(KeyEvent.KEY_PRESSED, keyCode));
    assertTrue(keypad.getKeyPressed() == expectedValue);
  }

  @Test
  @DisplayName("Key 0 is reachable and distinguishable from nothing being held")
  public void testKeyZeroIsReachable() {
    keypad.keyPressed(keyEvent(KeyEvent.KEY_PRESSED, KeyEvent.VK_X));
    assertTrue(keypad.getKeyPressed() == 0x0);
    assertTrue(keypad.getKeyPressed() != HexadecimaKeypad.NO_KEY);
  }

  @Test
  @DisplayName("A key with no keypad meaning reports nothing held")
  public void testUnmappedKeyReportsNothing() {
    keypad.keyPressed(keyEvent(KeyEvent.KEY_PRESSED, KeyEvent.VK_SPACE));
    assertTrue(keypad.getKeyPressed() == HexadecimaKeypad.NO_KEY);
  }

  @Test
  @DisplayName("Releasing a key clears the held state")
  public void testKeyReleasedClearsPressedState() {
    keypad.keyPressed(keyEvent(KeyEvent.KEY_PRESSED, KeyEvent.VK_1));
    keypad.keyReleased(keyEvent(KeyEvent.KEY_RELEASED, KeyEvent.VK_1));
    assertTrue(keypad.getKeyPressed() == HexadecimaKeypad.NO_KEY);
  }
}
