package a2;

/** One move: draw an edge on a grid: cell (r,c), direction 'H' or 'V'. */
public class DBMove {
    public final int r, c;  // top-left cell index for the edge
    public final char dir;  // 'H' (top edge of cell) or 'V' (left edge of cell)
    public DBMove(int r, int c, char dir) { this.r = r; this.c = c; this.dir = dir; }
}
