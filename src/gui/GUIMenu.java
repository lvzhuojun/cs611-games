package gui;

import javax.swing.*;
import java.awt.*;

public class GUIMenu {
    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("CS611 – GUI Menu");
            f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            f.setSize(360, 180);
            f.setLocationRelativeTo(null);

            JButton a1 = new JButton("Play A1: Sliding Puzzle (GUI)");
            JButton a2 = new JButton("Play A2: Dots & Boxes (GUI)");
            a1.addActionListener(e -> new gui.a1.A1Frame().showUI());
            a2.addActionListener(e -> new gui.a2.A2Frame().showUI());

            JPanel p = new JPanel(new GridLayout(3,1,8,8));
            p.setBorder(BorderFactory.createEmptyBorder(16,16,16,16));
            p.add(new JLabel("Choose a game:", SwingConstants.CENTER));
            p.add(a1); p.add(a2);
            f.setContentPane(p);
            f.setVisible(true);
        });
    }
}
