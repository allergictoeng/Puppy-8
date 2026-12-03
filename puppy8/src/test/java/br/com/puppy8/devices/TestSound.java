package br.com.puppy8.devices;

import static org.junit.jupiter.api.Assertions.assertTrue;

import br.com.puppy8.peripherals.Sound;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class TestSound {

  @Test
  @DisplayName("A Sound can be created without error")
  public void testCreateSound() {
    Sound sound = new Sound();
    assertTrue(sound != null);
  }

  @Test
  @DisplayName("play() and stop() are safe to call")
  public void testPlayAndStopAreSafe() {
    Sound sound = new Sound();
    sound.play();
    sound.stop();
    assertTrue(sound != null);
  }

  @Test
  @DisplayName("close() releases the output line and is safe to call twice")
  public void testCloseIsIdempotent() {
    Sound sound = new Sound();
    sound.close();
    sound.close();
    sound.play();
    sound.stop();
    assertTrue(!sound.isAvailable());
  }
}
