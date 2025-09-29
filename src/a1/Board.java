package a1;

import java.util.Arrays;

/** Board state: rows x cols sliding puzzle (row-major int array). */
public class Board {
    private final int rows, cols;
    private final int[] cells; // 0 = blank; 1..N = tiles

    public Board(int rows, int cols) {
        if (rows < 2 || cols < 2) throw new IllegalArgumentException("Board must be at least 2x2.");
        this.rows = rows; this.cols = cols;
        this.cells = new int[rows * cols];
        // Start in solved order: 1..(N-1), blank at end
        for (int i = 0; i < cells.length - 1; i++) cells[i] = i + 1;
        cells[cells.length - 1] = 0;
    }

    public int rows() { return rows; }
    public int cols() { return cols; }
    public int size() { return cells.length; }

    public int get(int r, int c) { return cells[r * cols + c]; }

    public int[] snapshot() { return Arrays.copyOf(cells, cells.length); }

    public int blankIndex() {
        for (int i = 0; i < cells.length; i++) if (cells[i] == 0) return i;
        throw new IllegalStateException("No blank found.");
    }

    public int indexOf(int value) {
        for (int i = 0; i < cells.length; i++) if (cells[i] == value) return i;
        return -1;
    }

    private boolean adjacent(int idxA, int idxB) {
        int ar = idxA / cols, ac = idxA % cols;
        int br = idxB / cols, bc = idxB % cols;
        return (ar == br && Math.abs(ac - bc) == 1) || (ac == bc && Math.abs(ar - br) == 1);
    }

    public boolean canSlide(int value) {
        if (value <= 0 || value >= rows * cols) return false; // 0 is blank; upper bound exclusive
        int t = indexOf(value); if (t < 0) return false;
        return adjacent(t, blankIndex());
    }

    public boolean slide(int value) {
        if (!canSlide(value)) return false;
        int t = indexOf(value), b = blankIndex();
        int tmp = cells[b]; cells[b] = cells[t]; cells[t] = tmp;
        return true;
    }

    public boolean isSolved() {
        for (int i = 0; i < cells.length - 1; i++) if (cells[i] != i + 1) return false;
        return cells[cells.length - 1] == 0;
    }
}
