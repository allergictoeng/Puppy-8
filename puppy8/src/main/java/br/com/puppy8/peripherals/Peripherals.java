package br.com.puppy8.peripherals;

public interface Peripherals {

  public void repaintScreen();

  public void clearScreen();

  public int readPixelValue(int indexLocal);

  public void writePixelValue(int indexLocal, int value);

  public void playSound();

  public void stopSound();

  /**
   * The keypad value currently held, or a negative number while nothing is held. It cannot be 0 for
   * "nothing", because 0 is a key.
   */
  public int getKeyPressed();
}
