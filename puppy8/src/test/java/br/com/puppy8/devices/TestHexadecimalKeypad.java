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
  @DisplayName("A fresh keypad reports that no key is pressed")
  public void testStartsWithNoKeyPressed() {
    assertTrue(keypad.getKeyPressed() == 0x0);
  }

  @ParameterizedTest(name = "key code {0} maps to keypad value {1}")
  @CsvSource({
    "49, 1", // physical 1
    "50, 2", // physical 2
    "81, 5", // physical Q
    "87, 6", // physical W
    "69, 7", // physical E
    "65, 9", // physical A
    "83, 10", // physical S
    "88, 14", // physical X
    "67, 15", // physical C
    "86, 0" // physical V is not mapped
  })
  @DisplayName("Physical keys are mapped to their keypad value")
  public void testKeyPressedMapping(int keyCode, int expectedValue) {
    keypad.keyPressed(keyEvent(KeyEvent.KEY_PRESSED, keyCode));
    assertTrue(keypad.getKeyPressed() == expectedValue);
  }

  @Test
  @DisplayName("Releasing a key clears the pressed state")
  public void testKeyReleasedClearsPressedState() {
    keypad.keyPressed(keyEvent(KeyEvent.KEY_PRESSED, KeyEvent.VK_1));
    keypad.keyReleased(keyEvent(KeyEvent.KEY_RELEASED, KeyEvent.VK_1));
    assertTrue(keypad.getKeyPressed() == 0x0);
  }
}
