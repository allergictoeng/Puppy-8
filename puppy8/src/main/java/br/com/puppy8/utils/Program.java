package br.com.puppy8.utils;

import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Program {

  private static final Logger LOGGER = Logger.getLogger(Program.class.getName());
  private static DataInputStream inputStream;
  private File file;

  public Program(String[] args) {

    if (args.length > 0) {
      try {
        file = new File(args[0]);
        Program.inputStream = new DataInputStream(Files.newInputStream(file.toPath()));
      } catch (IOException e) {
        if (LOGGER.isLoggable(Level.SEVERE)) {
          LOGGER.severe(
              String.format(
                  "Cannot open ROM \"%s\": %s%nUsage: java -jar <puppy8>.jar <rom-name>.ch8",
                  args[0], e.getMessage()));
        }
        System.exit(1);
      }
    } else {
      LOGGER.severe("Argument format: \"java -jar <puppy8>.jar <rom-name>.ch8\"");
      System.exit(1);
    }
  }

  public DataInputStream dataStream() {
    return Program.inputStream;
  }
}
