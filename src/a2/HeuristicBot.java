package a2;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Heuristic Bot:
 * EASY: random legal edge
 * MID : take boxes if possible; else avoid creating 3-edge boxes; else minimize risk
 * HARD: same as MID + better tie-breakers (prefer safe edges near border/corner; when forced, open smallest risk)
 */
class HeuristicBot implements Bot {
    private final Level lv;
    private final Random rng = new Random();

    HeuristicBot(Level lv) { this.lv = lv; }
    @Override public Level level() { return lv; }

    @Override
    public DBMove chooseMove(DBGrid grid, Rules rules) {
        List<DBMove> legal = allLegalMoves(grid);
        if (legal.isEmpty()) return fallback(grid); // shouldn't happen

        if (lv == Level.EASY) {
            return legal.get(rng.nextInt(legal.size()));
        }

        // 1) If any move completes a box now, take it (greedy capture chain)
        List<DBMove> captures = new ArrayList<>();
        for (DBMove m : legal) if (completesAnyBox(grid, m)) captures.add(m);
        if (!captures.isEmpty()) {
            // HARD: prefer captures that lead to another capture next (chain)
            if (lv == Level.HARD) {
                DBMove best = null; int bestNextCaps = -1;
                for (DBMove m : captures) {
                    int next = countImmediateCaptures(after(grid, m));
                    if (next > bestNextCaps) { bestNextCaps = next; best = m; }
                }
                return best;
            }
            // MID: any capture
            return captures.get(rng.nextInt(captures.size()));
        }

        // 2) No capture available: avoid creating 3-edge boxes for opponent
        List<DBMove> safe = new ArrayList<>();
        int bestRisk = Integer.MAX_VALUE;
        DBMove leastBad = legal.get(0);

        for (DBMove m : legal) {
            Risk r = riskOfMove(grid, m);
            if (r.newThreeEdges == 0) safe.add(m);
            if (r.newThreeEdges < bestRisk) { bestRisk = r.newThreeEdges; leastBad = m; }
        }

        if (!safe.isEmpty()) {
            if (lv == Level.MID) return safe.get(rng.nextInt(safe.size()));
            // HARD: tie-break safe by border preference
            DBMove best = null; int score = Integer.MIN_VALUE;
            for (DBMove m : safe) {
                int s = borderScore(grid, m);
                if (s > score) { score = s; best = m; }
            }
            return best;
        }

        // 3) All moves unsafe: choose the least bad
        if (lv == Level.HARD) {
            // prefer opening near border (heuristic chain control)
            DBMove best = leastBad; int score = Integer.MIN_VALUE;
            for (DBMove m : legal) {
                Risk r = riskOfMove(grid, m);
                int s = -10*r.newThreeEdges + borderScore(grid, m);
                if (s > score) { score = s; best = m; }
            }
            return best;
        }
        // MID fallback
        return leastBad;
    }

    // ---------- helpers ----------

    private List<DBMove> allLegalMoves(DBGrid g) {
        List<DBMove> list = new ArrayList<>();
        // horizontal (r in 0..rows, c in 0..cols-1)
        for (int r=0;r<=g.rows();r++)
            for (int c=0;c<g.cols();c++) {
                DBMove m = new DBMove(r,c,'H');
                if (g.isEdgeFree(m)) list.add(m);
            }
        // vertical (r in 0..rows-1, c in 0..cols)
        for (int r=0;r<g.rows();r++)
            for (int c=0;c<=g.cols();c++) {
                DBMove m = new DBMove(r,c,'V');
                if (g.isEdgeFree(m)) list.add(m);
            }
        return list;
    }

    private boolean completesAnyBox(DBGrid g, DBMove m) {
        // A move completes an adjacent box if after placing this edge, that box has 4 edges.
        // We can check around the affected boxes by counting edges around them BEFORE, then AFTER.
        if (m.dir=='H') {
            // affects (m.r-1,m.c) and (m.r,m.c)
            if (m.r>0 && willBoxComplete(g, m.r-1, m.c, m)) return true;
            if (m.r<g.rows() && willBoxComplete(g, m.r, m.c, m)) return true;
            return false;
        } else { // 'V'
            if (m.c>0 && willBoxComplete(g, m.r, m.c-1, m)) return true;
            if (m.c<g.cols() && willBoxComplete(g, m.r, m.c, m)) return true;
            return false;
        }
    }

    private boolean willBoxComplete(DBGrid g, int r, int c, DBMove m) {
        int e = edgesCount(g, r, c);
        if (e < 3) return false;
        // if e==3 and our edge is one of the missing edges, then completes
        if (m.dir=='H') {
            if (m.r==r && m.c==c && g.hasHEdge(r,c)==0) return true;           // top edge
            if (m.r==r+1 && m.c==c && g.hasHEdge(r+1,c)==0) return true;       // bottom edge
        } else {
            if (m.r==r && m.c==c && g.hasVEdge(r,c)==0) return true;           // left edge
            if (m.r==r && m.c==c+1 && g.hasVEdge(r,c+1)==0) return true;       // right edge
        }
        return false;
    }

    private int edgesCount(DBGrid g, int r, int c) {
        int e=0;
        e += g.hasHEdge(r,c);
        e += g.hasHEdge(r+1,c);
        e += g.hasVEdge(r,c);
        e += g.hasVEdge(r,c+1);
        return e;
    }

    /** Count number of immediate capture moves available on this grid (next turn). */
    private int countImmediateCaptures(DBGrid g) {
        int count = 0;
        // any box with exactly 3 edges → one capture exists
        for (int r=0;r<g.rows();r++)
            for (int c=0;c<g.cols();c++)
                if (edgesCount(g,r,c)==3) count++;
        return count;
    }

    private Risk riskOfMove(DBGrid g, DBMove m) {
        // how many boxes will have exactly 3 edges after we play m? (opponent gets captures)
        DBGrid sim = after(g, m);
        int three = 0;
        for (int r=0;r<g.rows();r++)
            for (int c=0;c<g.cols();c++)
                if (edgesCount(sim,r,c)==3) three++;
        return new Risk(three);
    }

    private int borderScore(DBGrid g, DBMove m) {
        // prefer playing on borders/corners when tie (slightly safer)
        int rows = g.rows(), cols = g.cols();
        if (m.dir=='H') {
            if (m.r==0 || m.r==rows) return 3;       // outer horizontal border
            if (m.c==0 || m.c==cols-1) return 2;
        } else {
            if (m.c==0 || m.c==cols) return 3;       // outer vertical border
            if (m.r==0 || m.r==rows-1) return 2;
        }
        return 1;
    }

    // Shallow simulate by copying grid via new DBGrid and replay existing edges
    private DBGrid after(DBGrid g, DBMove m) {
        DBGrid copy = new DBGrid(g.rows(), g.cols());
        // copy edges by querying accessors
        for (int r=0;r<=g.rows();r++)
            for (int c=0;c<g.cols();c++)
                if (g.hasHEdge(r,c)==1) copy.applyEdge(new DBMove(r,c,'H'), 1); // owner not important for count
        for (int r=0;r<g.rows();r++)
            for (int c=0;c<=g.cols();c++)
                if (g.hasVEdge(r,c)==1) copy.applyEdge(new DBMove(r,c,'V'), 1);
        copy.applyEdge(new DBMove(m.r, m.c, m.dir), 1);
        return copy;
    }

    private DBMove fallback(DBGrid g) {
        // in practice should not happen; return first free edge
        for (int r=0;r<=g.rows();r++)
            for (int c=0;c<g.cols();c++)
                if (g.hasHEdge(r,c)==0) return new DBMove(r,c,'H');
        for (int r=0;r<g.rows();r++)
            for (int c=0;c<=g.cols();c++)
                if (g.hasVEdge(r,c)==0) return new DBMove(r,c,'V');
        return new DBMove(0,0,'H');
    }

    private static class Risk { final int newThreeEdges; Risk(int n){ this.newThreeEdges=n; } }
}
