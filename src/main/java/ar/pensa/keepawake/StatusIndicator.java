package ar.pensa.keepawake;

import javax.swing.*;
import java.awt.*;

class StatusIndicator extends JPanel {

    private boolean active;

    public StatusIndicator(boolean active) {
        this.active = active;
        setPreferredSize(new Dimension(16, 16));
        setOpaque(false);
    }

    public void setActive(boolean active) { this.active = active; }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int s = Math.min(getWidth(), getHeight()) - 2;
        int x = (getWidth() - s) / 2;
        int y = (getHeight() - s) / 2;

        Color fill = active ? new Color(76, 175, 80) : new Color(244, 67, 54);
        g2.setColor(fill);
        g2.fillOval(x, y, s, s);

        g2.setColor(new Color(60, 60, 60));
        g2.drawOval(x, y, s, s);
    }
}
