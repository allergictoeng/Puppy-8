package br.com.puppy8.peripherals;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import javax.swing.JPanel;

public class Panel extends JPanel {
  public static final int COLUMNS = 64;
  public static final int ROWS = 32;
  private static final int PIXEL_SIZE = 10;

  /** The display's size at native scale; less room clips it rather than shrinking it. */
  public static final int WIDTH_PIXELS = COLUMNS * PIXEL_SIZE;

  public static final int HEIGHT_PIXELS = ROWS * PIXEL_SIZE;

  private byte[] screen;

  public Panel(byte[] screen) {
    super(true);
    this.screen = screen;
  }

  @Override
  public Dimension getPreferredSize() {
    return new Dimension(WIDTH_PIXELS, HEIGHT_PIXELS);
  }

  @Override
  public Dimension getMinimumSize() {
    return new Dimension(WIDTH_PIXELS, HEIGHT_PIXELS);
  }

  @Override
  public void paintComponent(Graphics graphics) {
    super.paintComponent(graphics);

    // No offscreen image: Swing already double-buffers, and allocating one per DRW meant 800KB of
    // garbage per sprite. Lit pixels are the minority, so the background is one fill and only the
    // set bits cost a rectangle.
    graphics.setColor(Color.BLACK);
    graphics.fillRect(0, 0, getWidth(), getHeight());
    graphics.setColor(Color.WHITE);

    for (int i = 0; i < this.screen.length; i++) {
      if (this.screen[i] != 0) {
        int positionX = i % COLUMNS;
        int positionY = i / COLUMNS;
        graphics.fillRect(positionX * PIXEL_SIZE, positionY * PIXEL_SIZE, PIXEL_SIZE, PIXEL_SIZE);
      }
    }
  }
}
