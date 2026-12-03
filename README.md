# Puppy-8

A CHIP-8 implementation in Java 21 (ho lord)

<img src="https://github.com/allergictoeng/Puppy-8/blob/master/img/ufo.png" width="45%"></img>
<img src="https://github.com/allergictoeng/Puppy-8/blob/master/img/missle.png" width="45%"></img>

> Chip-8 is a simple, interpreted, programming language which was first used on some do-it-yourself computer systems in the late 1970s and early 1980s. The COSMAC VIP, DREAM 6800, and ETI 660 computers are a few examples. These computers typically were designed to use a television as a display, had between 1 and 4K of RAM, and used a 16-key hexadecimal keypad for input. The interpreter took up only 512 bytes of memory, and programs, which were entered into the computer in hexadecimal, were even smaller. — [Cowgod's Chip-8 Technical Reference](http://devernay.free.fr/hacks/chip8/C8TECH10.HTM)

## Getting started

You need Java 21 or newer and Maven. Everything lives in the `puppy8/` module, so build from there:

```bash
cd puppy8
mvn package
```

## Usage

```bash
java -jar target/puppy8-0.0.1.jar path/to/rom.ch8
```

The emulator takes exactly one argument: the ROM to run. No ROM is bundled and `puppy8/roms/` is
ignored on purpose — ROMs carry their own licences. Drop one there and point at it:

```bash
java -jar target/puppy8-0.0.1.jar "roms/Space Invaders [David Winter].ch8"
```

### Controls

```
Chip8 Key   Keyboard
---------   ---------
 1 2 3 C     1 2 3 4
 4 5 6 D     q w e r
 7 8 9 E     a s d f
 A 0 B F     z x c v
```

The key a ROM prints on screen is the key you press. `0` is reachable like any other, and the keys
keep working while the debugger has focus — only the breakpoint field is exempt, so typing an address
does not play the game.

## The debugger

Start with the `puppy8.debug` system property to split the window: the display at the top, the
debugger strip underneath.

```bash
java -Dpuppy8.debug=true -jar target/puppy8-0.0.1.jar path/to/rom.ch8
```

The strip has three columns — emulator state with a memory view around the index register, the call
stack, and the code around the program counter — plus a row of controls:

| Control | What it does |
|---|---|
| `Run` / `Pause` | Start and stop the emulator thread |
| `Step` | Execute one instruction. Only enabled while paused, and it does not advance the timers |
| `Reset` | Program counter back to `0x200`, registers and display cleared |
| `Add BP` / `Remove BP` / `Clear BP` | Breakpoints, keyed by the address in the field |
| `Beep` | Play half a second of tone, to check that audio reaches the speakers |

Addresses are hexadecimal everywhere, and an address is the instruction that is *about* to run.
The code list marks the current `CALL` with `●` and a breakpoint with `▪`; clicking a line while
paused moves the program counter there. A breakpoint stops execution once per arrival, so `Run`
leaves it instead of trapping you on it. A breakpoint only fires when execution reaches its address —
`0x200` is visited once, at startup, so set it and press `Reset` before `Run`.

The display keeps its native 640x320 and is letterboxed in black rather than scaled, so the window
will not shrink below the display plus a usable strip.

## Sound

The emulator has one sound: a 440 Hz square wave written straight into a sampled output line. It does
not use MIDI — the reasoning is in `puppy8/docs/adr/0004-the-buzzer-writes-a-square-wave.md`. If no
output line opens, the emulator still runs and the strip reports `audio: unavailable` instead of
going quiet without explanation.

Most ROMs only make noise if they set the sound timer (`Fx18`); some, including the commonly
circulated Space Invaders, contain no such instruction at all.

## Building and checking

```bash
cd puppy8
mvn test      # unit tests
mvn verify    # tests, then the gates
```

`verify` fails on four things: JUnit, a JaCoCo floor of 80% line coverage on the testable classes,
PMD at priority 2, and Spotless (google-java-format). Checkstyle also runs over the project's
`google_checks.xml`, but reports without failing the build.

The Swing views — `Emulator`, `EmulatorController`, `Frame`, `Panel`, `DebugPanel` — are excluded
from coverage and carry no automated tests. They need a display, and their behaviour is verified by
running the emulator. ADR-0003 records what that costs and why the alternative was rejected.

## Where the reasoning lives

Decisions here are written down rather than remembered:

- `puppy8/GLOSSARY.md` — the words this project uses, and the ones it refuses to use
- `puppy8/docs/adr/` — each decision with the alternatives that were rejected and why
- `puppy8/AGENTS.md` — how the coding agents working on this repo are configured

## App roms (.ch8)

https://github.com/dmatlack/chip8/tree/master/roms
https://www.zophar.net/pdroms/chip8/chip-8-games-pack.html

## Extras

https://en.wikipedia.org/wiki/CHIP-8
https://github.com/tobiasvl/awesome-chip-8
https://github.com/rafzby/chip8-emulator/

### For coders

This code is not optimized, the main reason is, its a study code.
