package gui.a1;

import a1.Board;
import a1.Randomizer;

class A1Controller {
    private final A1View view;
    private Board board;
    private final Randomizer rnd = new Randomizer();

    A1Controller(A1View view){ this.view=view; }

    void startNew(int rows, int cols) {
        board = new Board(rows, cols);
        rnd.shuffle(board, Math.max(60, rows * cols * 10));
        refresh();
    }

    void reset() {
        rnd.shuffle(board, Math.max(60, board.rows() * board.cols() * 10));
        refresh();
    }

    private void refresh() {
        int[][] snap = new int[board.rows()][board.cols()];
        for (int r=0;r<board.rows();r++)
            for (int c=0;c<board.cols();c++)
                snap[r][c] = board.get(r,c);

        view.bind(snap, board.rows(), board.cols(), val -> {
            if (board.canSlide(val)) {
                board.slide(val);
                if (board.isSolved()) {
                    refresh();
                    javax.swing.JOptionPane.showMessageDialog(null, "Solved! 🎉");
                } else {
                    refresh();
                }
            }
        });
    }
}
