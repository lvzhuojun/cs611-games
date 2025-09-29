package gui.a1;

import gui.base.BaseFrame;

import javax.swing.*;
import java.awt.*;

public class A1Frame extends BaseFrame {
    public A1Frame() { super("A1 – Sliding Puzzle (GUI, MVC)", 520, 560); }

    public void showUI() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JComboBox<String> sizeBox = new JComboBox<>(new String[]{"3x3","4x4","5x5","Custom..."});
        JButton newBtn = new JButton("New");
        JButton resetBtn = new JButton("Reset");
        top.add(new JLabel("Size:")); top.add(sizeBox); top.add(newBtn); top.add(resetBtn);
        content.add(top, BorderLayout.NORTH);

        A1View view = new A1View();
        A1Controller controller = new A1Controller(view);
        content.add(view, BorderLayout.CENTER);

        newBtn.addActionListener(e -> {
            String sel = (String) sizeBox.getSelectedItem();
            if ("Custom...".equals(sel)) {
                String r = JOptionPane.showInputDialog(this, "Rows (>=2):", "3");
                String c = JOptionPane.showInputDialog(this, "Cols (>=2):", "3");
                controller.startNew(parse(r,3), parse(c,3));
            } else {
                int n = sel.charAt(0) - '0';
                controller.startNew(n, n);
            }
        });
        resetBtn.addActionListener(e -> controller.reset());

        controller.startNew(3,3);
        setVisible(true);
    }

    private int parse(String s, int dft) {
        try { return Math.max(2, Integer.parseInt(s)); } catch (Exception ignore) { return dft; }
    }
}
