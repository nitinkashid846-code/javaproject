package quiz.ui;

import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;

/** Flat rounded card with a one-pixel border. */
public class RoundedPanel extends JPanel {
    private final int radius;
    private Color fillColor;
    private Color borderColor;

    public RoundedPanel() {
        this(null, 16, Theme.CARD, Theme.BORDER);
    }

    public RoundedPanel(LayoutManager layout, int radius, Color fillColor, Color borderColor) {
        super(layout);
        this.radius = radius;
        this.fillColor = fillColor;
        this.borderColor = borderColor;
        setOpaque(false);
    }

    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
        repaint();
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth();
            int height = getHeight();
            if (width <= 1 || height <= 1) {
                return;
            }
            int arc = radius * 2;
            g2.setColor(fillColor);
            g2.fillRoundRect(1, 1, width - 2, height - 2, arc, arc);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(1, 1, width - 3, height - 3, arc, arc);
            }
        } finally {
            g2.dispose();
        }
        super.paintComponent(graphics);
    }
}
