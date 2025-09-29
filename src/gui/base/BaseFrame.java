package gui.base;

import javax.swing.*;
import java.awt.*;

public class BaseFrame extends JFrame {
    protected final JPanel content = new JPanel(new BorderLayout());

    public BaseFrame(String title, int w, int h) {
        super(title);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(w, h);
        setLocationRelativeTo(null);
        setContentPane(content);
    }

    protected void info(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
    protected void warn(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Warning", JOptionPane.WARNING_MESSAGE);
    }
}
