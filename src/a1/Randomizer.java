package a1;

import java.util.Random;

/** Shuffle by blank random-walk from solved state → always solvable. */
public class Randomizer {
    private final Random rng;
    public Randomizer() { this.rng = new Random(); }
    public Randomizer(long seed) { this.rng = new Random(seed); }

    public void shuffle(Board board, int steps) {
        int lastDir = -1; // 0 up,1 down,2 left,3 right; -1 means none
        for (int i = 0; i < steps; i++) lastDir = step(board, lastDir);
    }

    private int step(Board board, int lastDir) {
        int rows = board.rows(), cols = board.cols();
        int b = board.blankIndex(), br = b / cols, bc = b % cols;
        int[][] dir = { {-1,0}, {1,0}, {0,-1}, {0,1} }; // up,down,left,right
        int[] opp = {1,0,3,2};
        int[] cand = new int[4]; int k = 0;

        for (int d = 0; d < 4; d++) {
            if (lastDir != -1 && opp[lastDir] == d) continue; // avoid immediate backtrack
            int nr = br + dir[d][0], nc = bc + dir[d][1];
            if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) cand[k++] = d;
        }
        if (k == 0) { // if blocked by no-backtrack rule, allow any legal
            for (int d = 0; d < 4; d++) {
                int nr = br + dir[d][0], nc = bc + dir[d][1];
                if (nr >= 0 && nr < rows && nc >= 0 && nc < cols) cand[k++] = d;
            }
        }
        int pick = cand[rng.nextInt(k)];
        int nr = br + dir[pick][0], nc = bc + dir[pick][1];
        int idx = nr * cols + nc;
        int tileVal = board.snapshot()[idx];
        board.slide(tileVal);
        return pick;
    }
}
