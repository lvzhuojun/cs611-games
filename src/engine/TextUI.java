package engine;

import java.util.Scanner;

/** Tiny terminal UI helper with optional ANSI color and safe input parsing. */
public class TextUI {
    private final Scanner sc = new Scanner(System.in);
    private boolean color = true;

    public void setColor(boolean on) { color = on; }
    public boolean isColor() { return color; }

    public String colorCyan(String s) {
        if (!color) return s;
        return "\u001B[36m" + s + "\u001B[0m";
    }
    public String colorRed(String s) {
        if (!color) return s;
        return "\u001B[31m" + s + "\u001B[0m";
    }
    public String colorGreen(String s) {
        if (!color) return s;
        return "\u001B[32m" + s + "\u001B[0m";
    }
    public String bold(String s) {
        if (!color) return s;
        return "\u001B[1m" + s + "\u001B[0m";
    }

    public void println(String s) { System.out.println(s); }
    public void print(String s) { System.out.print(s); }

    /** Read a whole trimmed line (safe). */
    public String nextLine() { return sc.nextLine().trim(); }

    /** Try parse int; return null on failure. */
    public Integer tryParseInt(String s) {
        try { return Integer.parseInt(s); } catch (NumberFormatException e) { return null; }
    }
}
