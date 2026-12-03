package br.com.puppy8.peripherals;

import javax.sound.midi.MidiChannel;
import javax.sound.midi.MidiSystem;
import javax.sound.midi.MidiUnavailableException;
import javax.sound.midi.Synthesizer;

/**
 * The emulator's only audio output. A failed open is not fatal: the emulator keeps running and
 * {@link #isAvailable()} reports that nothing is listening. It owns an OS resource, so it also owns
 * that resource's lifetime: the runner closes it before building the next one.
 */
public class Sound implements AutoCloseable {
  private Synthesizer synthesizer;
  private MidiChannel midiChannel;

  public Sound() {
    try {
      synthesizer = MidiSystem.getSynthesizer();
      synthesizer.open();
      midiChannel = synthesizer.getChannels()[0];
    } catch (MidiUnavailableException e) {
      e.printStackTrace();
    }
  }

  /** Whether an output channel was obtained at all. */
  public boolean isAvailable() {
    return midiChannel != null;
  }

  public void play() {
    if (midiChannel != null) {
      midiChannel.noteOn(60, 50);
    }
  }

  public void stop() {
    if (midiChannel != null) {
      midiChannel.noteOff(60);
    }
  }

  /** Releases the synthesizer. Safe to call twice, and safe after a failed open. */
  @Override
  public void close() {
    if (synthesizer != null) {
      synthesizer.close();
      synthesizer = null;
    }
    midiChannel = null;
  }
}
