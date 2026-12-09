package utils;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

public class FileLogger {

    private PrintWriter writer = null;

    public FileLogger(String name) {
        try {
            File f = new File("resources/logs/" + name + ".txt");
            this.writer = new PrintWriter(new FileWriter(f));
        } catch (IOException e) {
            IO.println(e);
            IO.println("Failed to initialize file logger, dumping in console instead");
        }
    }

    public void println(String text) {
        if (writer == null) {
            IO.println(text);
            return;
        }

        writer.println(text);
        writer.flush();
    }

    public void print(String text) {
        if (writer == null) {
            IO.println(text);
            return;
        }

        writer.print(text);
        writer.flush();
    }

    public void flush() {
        writer.flush();
    }

}
