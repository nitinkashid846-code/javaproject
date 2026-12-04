package quiz.ui;

import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Flat rounded button with a restrained hover state. */
public class RoundedButton extends JButton {
    private final int radius;
    private final boolean primary;
    private boolean active;

    public RoundedButton(String text, boolean primary) {
        this(text, primary, 14);
    }

    public RoundedButton(String text, boolean primary, int radius) {
        super(text);
        this.primary = primary;
        this.radius = radius;
        setFont(Theme.FONT_BODY_BOLD);
        setForeground(Theme.TEXT);
        setOpaque(false);
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(new EmptyBorder(11, 20, 11, 20));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                repaint();
            }
        });
    }

    public void setActive(boolean active) {
        this.active = active;
        repaint();
    }

    public boolean isActive() {
        return active;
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

            boolean hover = getModel().isRollover() && isEnabled();
            boolean pressed = getModel().isPressed() && isEnabled();
            Color fill = Theme.BUTTON;
            Color border = active || primary ? Theme.BORDER_LIGHT : Theme.BORDER;
            Color text = Theme.TEXT;

            if (!isEnabled()) {
                fill = Theme.CARD;
                border = new Color(0x2A2D32);
                text = Theme.TEXT_MUTED;
            } else if (pressed) {
                fill = new Color(0x202329);
                border = Theme.BORDER_LIGHT;
            } else if (hover) {
                fill = Theme.BUTTON_HOVER;
                border = Theme.BORDER_LIGHT;
            } else if (active) {
                fill = new Color(0x2A2E34);
                border = Theme.BORDER_LIGHT;
            }

            g2.setColor(fill);
            g2.fillRoundRect(1, 1, width - 2, height - 2, radius * 2, radius * 2);
            g2.setColor(border);
            g2.drawRoundRect(1, 1, width - 3, height - 3, radius * 2, radius * 2);
            setForeground(text);
        } finally {
            g2.dispose();
        }
        super.paintComponent(graphics);
    }
}
