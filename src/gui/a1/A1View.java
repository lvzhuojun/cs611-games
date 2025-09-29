package gui.a1;

import javax.swing.*;
import java.awt.*;

class A1View extends JPanel {
    int rows, cols;
    int[][] values;
    java.util.function.IntConsumer onClickTile;

    void bind(int[][] snapshot, int r, int c, java.util.function.IntConsumer onClick) {
        this.rows=r; this.cols=c; this.values=snapshot; this.onClickTile=onClick;
        rebuild();
    }

    private void rebuild() {
        removeAll();
        setLayout(new GridLayout(rows, cols, 6, 6));
        for (int r=0; r<rows; r++) {
            for (int c=0; c<cols; c++) {
                int v = values[r][c];
                JButton b = new JButton(v == 0 ? "" : Integer.toString(v));
                b.setFont(b.getFont().deriveFont(Font.BOLD, 24f));
                b.setFocusPainted(false);
                b.setEnabled(v != 0);
                int val = v;
                b.addActionListener(e -> { if (onClickTile != null) onClickTile.accept(val); });
                add(b);
            }
        }
        revalidate(); repaint();
    }
}
