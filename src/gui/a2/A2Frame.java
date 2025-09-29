package gui.a2;

import gui.base.BaseFrame;

import javax.swing.*;
import java.awt.*;

public class A2Frame extends BaseFrame {
    public A2Frame() { super("A2 – Dots & Boxes (GUI, MVC)", 760, 660); }

    public void showUI() {
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));
        JComboBox<String> size = new JComboBox<>(new String[]{"2x2","3x3","4x4","Custom..."});
        JComboBox<String> mode = new JComboBox<>(new String[]{"Human vs Human","Human vs AI","AI vs AI"});
        JComboBox<String> p1Lv = new JComboBox<>(new String[]{"EASY","MID","HARD"});
        JComboBox<String> p2Lv = new JComboBox<>(new String[]{"EASY","MID","HARD"});
        JButton newBtn = new JButton("New");
        top.add(new JLabel("Size:")); top.add(size);
        top.add(new JLabel("Mode:")); top.add(mode);
        top.add(new JLabel("P1 AI:")); top.add(p1Lv);
        top.add(new JLabel("P2 AI:")); top.add(p2Lv);
        top.add(newBtn);
        content.add(top, BorderLayout.NORTH);

        A2View view = new A2View();
        A2Controller controller = new A2Controller(view);
        content.add(view, BorderLayout.CENTER);

        newBtn.addActionListener(e -> {
            int r=2,c=2;
            String sel = (String) size.getSelectedItem();
            if ("Custom...".equals(sel)) {
                r = parse(JOptionPane.showInputDialog(this, "Rows (>=1):", "3"), 2, 1);
                c = parse(JOptionPane.showInputDialog(this, "Cols (>=1):", "3"), 2, 1);
            } else { r = c = sel.charAt(0) - '0'; }

            A2Controller.Mode m = A2Controller.Mode.values()[mode.getSelectedIndex()];
            controller.configureAI(
                    m,
                    p1Lv.getSelectedIndex(), // 0/1/2
                    p2Lv.getSelectedIndex()
            );
            controller.startNew(r, c);
        });

        // 默认启动
        controller.configureAI(A2Controller.Mode.HA, 0, 1); // 默认人机(P1=Human, P2=AI MID)
        controller.startNew(2,2);
        setVisible(true);
    }

    private int parse(String s, int dft, int min) {
        try { return Math.max(min, Integer.parseInt(s)); } catch (Exception e) { return dft; }
    }
}
