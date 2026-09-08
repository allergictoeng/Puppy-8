package br.com.puppy8.devices;

import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.puppy8.peripherals.Screen;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class TestScreen {

  Screen screen;

  @BeforeEach
  public void init() {
    screen = new Screen(Screen.SCREEN_SIZE);
  }

  @Test
  @DisplayName("Write and read back a pixel value")
  public void testWriteAndReadPixel() {
    screen.writePixelValue(100, 0x2);
    assertTrue(screen.readPixelValue(100) == 0x2);
  }

  @Test
  @DisplayName("The screen buffer holds SCREEN_SIZE pixels")
  public void testScreenSize() {
    assertTrue(screen.getScreen().length == Screen.SCREEN_SIZE);
  }

  @Test
  @DisplayName("clearScreen() resets every pixel")
  public void testClearScreen() {
    screen.writePixelValue(100, 0x2);
    screen.clearScreen();
    assertTrue(screen.readPixelValue(100) == 0x0);
  }

  @ParameterizedTest
  @ValueSource(ints = {-1, Screen.SCREEN_SIZE})
  @DisplayName("Writing outside the screen bounds clears the whole screen")
  public void testWriteOutOfBoundsClearsScreen(int position) {
    screen.writePixelValue(100, 0x2);
    screen.writePixelValue(position, 0x1);
    assertTrue(screen.readPixelValue(100) == 0x0);
  }

  @ParameterizedTest
  @ValueSource(ints = {-1, Screen.SCREEN_SIZE})
  @DisplayName("Reading outside the screen bounds clears it before failing")
  public void testReadOutOfBoundsClearsScreen(int position) {
    screen.writePixelValue(100, 0x2);

    boolean outOfBounds = false;
    try {
      screen.readPixelValue(position);
    } catch (ArrayIndexOutOfBoundsException e) {
      outOfBounds = true;
    }

    assertTrue(outOfBounds);
    assertTrue(screen.readPixelValue(100) == 0x0);
  }
}
