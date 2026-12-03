# Puppy-8

A CHIP-8 emulator in Java 21, with a debugger strip.

## Running

```bash
mvn package
java -jar target/puppy8-0.0.1.jar path/to/rom.ch8
```

The emulator takes exactly one argument: the ROM to run. There is no bundled ROM, and `roms/` is
ignored on purpose — ROMs carry their own licences. Drop one there and point at it:

```bash
java -jar target/puppy8-0.0.1.jar "roms/Space Invaders [David Winter].ch8"
```

Keys use the canonical CHIP-8 layout, so the key a ROM prints on screen is the key you press:

```
 1 2 3 4   ->   1 2 3 C
 Q W E R         4 5 6 D
 A S D F         7 8 9 E
 Z X C V         A 0 B F
```

## The debugger

Run with the `puppy8.debug` system property to split the window: the display at the top, the
debugger strip underneath.

```bash
java -Dpuppy8.debug=true -jar target/puppy8-0.0.1.jar path/to/rom.ch8
```

The strip has three columns — emulator state with a memory view around the index register, the call
stack, and the code around the program counter — plus a row of controls:

| Control | What it does |
|---|---|
| `Run` / `Pause` | Start and stop the emulator thread |
| `Step` | Execute one instruction. Only enabled while paused |
| `Reset` | Program counter to `0x200`, registers and display cleared |
| `Add BP` / `Remove BP` / `Clear BP` | Breakpoints, keyed by the address in the field |
| `Beep` | Play half a second of tone, to check that audio reaches the speakers |

Addresses are hexadecimal everywhere. The code list marks the current `CALL` with `●` and a
breakpoint with `▪`; clicking a line while paused moves the program counter there. A breakpoint stops
execution once per arrival, so `Run` leaves it instead of trapping you on it.

## Sound

The emulator has one sound: a 440 Hz square wave, written straight into a sampled output line. It
does not use MIDI — the reasoning is in `docs/adr/0004-the-buzzer-writes-a-square-wave.md`. If no
output line opens, the emulator still runs and the strip says `audio: unavailable` rather than going
quiet without explanation.

Most ROMs only make noise if they set the sound timer (`Fx18`); some, including the commonly
circulated Space Invaders, contain no such instruction at all.

## Building and checking

```bash
mvn test      # unit tests
mvn verify    # tests, then the gates
```

`verify` fails on four things: JUnit, a JaCoCo floor of 80% line coverage on the testable classes,
PMD at priority 2, and Spotless (google-java-format). Checkstyle also runs, over the project's
`google_checks.xml`, but reports without failing the build.

The Swing views — `Emulator`, `EmulatorController`, `Frame`, `Panel`, `DebugPanel` — are excluded
from coverage and carry no automated tests. They need a display, and their behaviour is verified by
running the emulator. ADR-0003 records what that costs and why the alternative was rejected.

## Documentation

- `GLOSSARY.md` — the words this project uses, and the ones it refuses to use
- `docs/adr/` — decisions, with the alternatives that were rejected and why
- `AGENTS.md` — how the coding agents working on this repo are configured
