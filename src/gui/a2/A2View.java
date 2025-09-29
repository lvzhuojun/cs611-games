package gui.a2;

import a2.DBMove;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;
import java.util.function.IntBinaryOperator;
import java.util.function.IntUnaryOperator;

class A2View extends JPanel {
    int rows, cols;
    IntUnaryOperator getOwner;         // idx=r*10000+c → owner
    IntBinaryOperator hasH, hasV;      // (r,c) → 1/0
    Consumer<DBMove> onEdge;           // 点击边时的回调

    private final int PAD=40, DOT=10, TH=10;

    void bind(int r, int c,
              IntUnaryOperator ownerFn,
              IntBinaryOperator hasHFn,
              IntBinaryOperator hasVFn,
              Consumer<DBMove> onEdgeClick) {
        this.rows=r; this.cols=c;
        this.getOwner=ownerFn; this.hasH=hasHFn; this.hasV=hasVFn;
        this.onEdge=onEdgeClick;
        repaint();
    }

    A2View() {
        addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) {
                DBMove m = pick(e.getX(), e.getY());
                if (m!=null && onEdge!=null) onEdge.accept(m);
            }
        });
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (rows<=0 || cols<=0) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w=getWidth(), h=getHeight();
        int cw=Math.min(Math.max(40,(w-2*PAD)/cols), Math.max(40,(h-2*PAD)/rows));
        int ox=(w - cw*cols)/2, oy=(h - cw*rows)/2;

        // boxes
        for (int r=0;r<rows;r++){
            for(int c=0;c<cols;c++){
                int own=getOwner.applyAsInt(r*10000+c);
                if(own!=0){
                    g2.setColor(own==1 ? new Color(220,240,255) : new Color(240,220,255));
                    g2.fillRect(ox+c*cw+6, oy+r*cw+6, cw-12, cw-12);
                }
            }
        }

        g2.setStroke(new BasicStroke(3f));
        // H edges
        for(int r=0;r<=rows;r++){
            for(int c=0;c<cols;c++){
                int x1=ox+c*cw, y1=oy+r*cw;
                g2.setColor(hasH.applyAsInt(r,c)==1? Color.BLACK : new Color(210,210,210));
                g2.drawLine(x1,y1,x1+cw,y1);
            }
        }
        // V edges
        for(int r=0;r<rows;r++){
            for(int c=0;c<=cols;c++){
                int x1=ox+c*cw, y1=oy+r*cw;
                g2.setColor(hasV.applyAsInt(r,c)==1? Color.BLACK : new Color(210,210,210));
                g2.drawLine(x1,y1,x1,y1+cw);
            }
        }
        // dots
        g2.setColor(Color.DARK_GRAY);
        for(int r=0;r<=rows;r++){
            for(int c=0;c<=cols;c++){
                int x=ox+c*cw-DOT/2, y=oy+r*cw-DOT/2;
                g2.fillOval(x,y,DOT,DOT);
            }
        }
    }

    private DBMove pick(int mx,int my){
        int w=getWidth(), h=getHeight();
        int cw=Math.min(Math.max(40,(w-2*PAD)/cols), Math.max(40,(h-2*PAD)/rows));
        int ox=(w - cw*cols)/2, oy=(h - cw*rows)/2;

        for(int r=0;r<=rows;r++){
            for(int c=0;c<cols;c++){
                int x1=ox+c*cw, y1=oy+r*cw;
                if(mx>=x1 && mx<=x1+cw && Math.abs(my-y1)<=TH/2) return new DBMove(r,c,'H');
            }
        }
        for(int r=0;r<rows;r++){
            for(int c=0;c<=cols;c++){
                int x1=ox+c*cw, y1=oy+r*cw;
                if(my>=y1 && my<=y1+cw && Math.abs(mx-x1)<=TH/2) return new DBMove(r,c,'V');
            }
        }
        return null;
    }
}
