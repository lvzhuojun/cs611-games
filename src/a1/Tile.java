package a1;

/** Single tile; 0 represents the blank. */
public class Tile extends Piece {
    private final int value;
    public Tile(int value) { this.value = value; }
    public int getValue() { return value; }
    @Override public boolean isBlank() { return value == 0; }
    @Override public String toString() { return isBlank() ? " " : Integer.toString(value); }
}
