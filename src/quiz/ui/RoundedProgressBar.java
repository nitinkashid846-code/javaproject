package quiz.ui;

import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Small flat progress bar that matches the dark theme. */
public final class RoundedProgressBar extends JComponent {
    private double value;

    public RoundedProgressBar() {
        setOpaque(false);
        setPreferredSize(new Dimension(200, 10));
        setMinimumSize(new Dimension(80, 10));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 10));
    }

    /** Sets progress from 0.0 to 1.0. */
    public void setProgress(double value) {
        this.value = Math.max(0.0, Math.min(1.0, value));
        repaint();
    }

    public double getProgress() {
        return value;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth();
            int height = Math.min(getHeight(), 10);
            int y = (getHeight() - height) / 2;
            int arc = height;

            g2.setColor(Theme.BUTTON);
            g2.fillRoundRect(0, y, width, height, arc, arc);

            int filled = (int) Math.round(width * value);
            if (filled > 0) {
                g2.setColor(value >= 0.999 ? Theme.TEXT : Theme.TEXT_SECONDARY);
                g2.fillRoundRect(0, y, Math.max(height, filled), height, arc, arc);
            }

            g2.setColor(Theme.BORDER);
            g2.drawRoundRect(0, y, width - 1, height - 1, arc, arc);
        } finally {
            g2.dispose();
        }
    }
}
