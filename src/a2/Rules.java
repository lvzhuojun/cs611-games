package a2;

/** Rules & parameters to support scalability/extendibility. */
public class Rules {
    public final int rows, cols; // number of boxes (not dots)
    public final boolean extraTurnOnBox; // standard dots&boxes rule

    public Rules(int rows, int cols, boolean extraTurnOnBox) {
        if (rows < 1 || cols < 1) throw new IllegalArgumentException("rows/cols >= 1");
        this.rows = rows; this.cols = cols; this.extraTurnOnBox = extraTurnOnBox;
    }

    public static Rules standard(int r, int c) { return new Rules(r, c, true); }
}
