package a2;

public class DBGrid {
    private final int rows, cols;
    private final boolean[][] H; // (rows+1) x cols
    private final boolean[][] V; // rows x (cols+1)
    private final int[][] owner; // rows x cols; 0 none, 1 P1, 2 P2

    public DBGrid(int rows, int cols) {
        this.rows = rows; this.cols = cols;
        H = new boolean[rows + 1][cols];
        V = new boolean[rows][cols + 1];
        owner = new int[rows][cols];
    }

    public int rows() { return rows; }
    public int cols() { return cols; }

    public boolean isEdgeFree(DBMove m) {
        if (m.dir == 'H') return inRangeH(m.r, m.c) && !H[m.r][m.c];
        if (m.dir == 'V') return inRangeV(m.r, m.c) && !V[m.r][m.c];
        return false;
    }

    public boolean applyEdge(DBMove m, int player) {
        boolean madeBox = false;
        if (m.dir == 'H' && inRangeH(m.r, m.c) && !H[m.r][m.c]) {
            H[m.r][m.c] = true;
            if (m.r > 0 && isBoxComplete(m.r - 1, m.c)) { owner[m.r - 1][m.c] = player; madeBox = true; }
            if (m.r < rows && isBoxComplete(m.r, m.c))   { owner[m.r][m.c]     = player; madeBox = true; }
            return madeBox;
        } else if (m.dir == 'V' && inRangeV(m.r, m.c) && !V[m.r][m.c]) {
            V[m.r][m.c] = true;
            if (m.c > 0 && isBoxComplete(m.r, m.c - 1)) { owner[m.r][m.c - 1] = player; madeBox = true; }
            if (m.c < cols && isBoxComplete(m.r, m.c))   { owner[m.r][m.c]     = player; madeBox = true; }
            return madeBox;
        }
        return false;
    }

    private boolean isBoxComplete(int r, int c) {
        return H[r][c] && H[r + 1][c] && V[r][c] && V[r][c + 1];
    }

    private boolean inRangeH(int r, int c) { return (0 <= r && r <= rows) && (0 <= c && c < cols); }
    private boolean inRangeV(int r, int c) { return (0 <= r && r < rows)  && (0 <= c && c <= cols); }

    public int score(int player) {
        int s = 0;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (owner[r][c] == player) s++;
        return s;
    }

    public boolean isFull() {
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (owner[r][c] == 0) return false;
        return true;
    }

    // ---- Read-only accessors for GUI (return 0/1 int for easy functional binding) ----
    public int hasHEdge(int r, int c) {
        return (r >= 0 && r <= rows && c >= 0 && c < cols && H[r][c]) ? 1 : 0;
    }
    public int hasVEdge(int r, int c) {
        return (r >= 0 && r < rows && c >= 0 && c <= cols && V[r][c]) ? 1 : 0;
    }
    public int getOwner(int r, int c) {
        return (r >= 0 && r < rows && c >= 0 && c < cols) ? owner[r][c] : 0;
    }
    public String render() {
        StringBuilder sb = new StringBuilder();
        // 打印水平边
        for (int r = 0; r <= rows; r++) {
            for (int c = 0; c < cols; c++) {
                sb.append("+");
                sb.append(H[r][c] ? "---" : "   ");
            }
            sb.append("+\n");
            if (r < rows) {
                for (int c = 0; c <= cols; c++) {
                    sb.append(V[r][c] ? "|" : " ");
                    if (c < cols) {
                        int own = owner[r][c];
                        if (own == 0) sb.append("   ");
                        else sb.append(" " + own + " ");
                    }
                }
                sb.append("\n");
            }
        }
        return sb.toString();
    }
}
