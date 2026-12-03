package br.com.puppy8.peripherals;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.SourceDataLine;

/**
 * The emulator's only audio output. CHIP-8 has exactly one sound — a tone that exists while the
 * sound timer is above zero — so this writes a square wave straight into a sampled line. It is not
 * a MIDI instrument: MIDI carries an instrument's identity and a synthesiser's latency, and neither
 * is wanted for a buzzer (see ADR-0004).
 *
 * <p>A failed open is not fatal: the emulator keeps running and {@link #isAvailable()} reports that
 * nothing is listening. It owns an OS resource, so it also owns that resource's lifetime: the
 * runner closes it before building the next one.
 */
public class Sound implements AutoCloseable {

  private static final float SAMPLE_RATE = 44100f;
  private static final int TONE_HZ = 440;
  private static final short AMPLITUDE = 8000;
  private static final int BUFFER_BYTES = 512;
  private static final int IDLE_SLEEP_MILLIS = 4;

  private final SourceDataLine line;
  private final Thread writer;
  private volatile boolean sounding;
  private volatile boolean running;
  private volatile boolean closed;

  public Sound() {
    SourceDataLine opened = null;
    try {
      AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
      opened =
          (SourceDataLine) AudioSystem.getLine(new DataLine.Info(SourceDataLine.class, format));
      opened.open(format);
      opened.start();
    } catch (LineUnavailableException | IllegalArgumentException e) {
      opened = null;
    }
    this.line = opened;
    this.running = opened != null;
    this.writer = opened == null ? null : new Thread(this::writeTone, "puppy8-sound");
    if (this.writer != null) {
      this.writer.setDaemon(true);
      this.writer.start();
    }
  }

  /** Whether an output line was obtained at all. */
  public boolean isAvailable() {
    return line != null && !closed;
  }

  public void play() {
    if (line != null) {
      sounding = true;
    }
  }

  public void stop() {
    if (line != null) {
      sounding = false;
    }
  }

  /** Releases the line and stops the writer. Safe to call twice, and safe after a failed open. */
  @Override
  public void close() {
    closed = true;
    sounding = false;
    running = false;
    if (writer != null) {
      writer.interrupt();
    }
    if (line != null) {
      line.close();
    }
  }

  /** How far the phase advances per sample, so a period lasts SAMPLE_RATE / TONE_HZ samples. */
  static double toneStep() {
    return (double) TONE_HZ / SAMPLE_RATE;
  }

  /** The square wave itself: loud for the first half of the period, quiet for the second. */
  static short sampleFor(double phase) {
    return phase < 0.5 ? AMPLITUDE : (short) -AMPLITUDE;
  }

  private void writeTone() {
    byte[] buffer = new byte[BUFFER_BYTES];
    double phase = 0;
    double step = toneStep();
    boolean flushed = true;
    while (running) {
      try {
        if (!sounding) {
          if (!flushed) {
            line.flush();
            flushed = true;
          }
          Thread.sleep(IDLE_SLEEP_MILLIS);
          continue;
        }
        flushed = false;
        for (int index = 0; index < buffer.length; index += 2) {
          short sample = sampleFor(phase);
          buffer[index] = (byte) (sample & 0xFF);
          buffer[index + 1] = (byte) ((sample >> 8) & 0xFF);
          phase += step;
          if (phase >= 1.0) {
            phase -= 1.0;
          }
        }
        line.write(buffer, 0, buffer.length);
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        return;
      } catch (IllegalStateException e) {
        return; // the line was closed underneath us
      }
    }
  }
}
