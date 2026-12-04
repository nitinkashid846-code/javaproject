package quiz.ui;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/** Clickable, keyboard-accessible answer option card. */
public final class OptionCard extends JPanel {
    private static final char[] LETTERS = {'A', 'B', 'C', 'D'};

    private final int index;
    private final String optionText;
    private final JLabel textLabel;
    private final Consumer<OptionCard> onSelect;
    private boolean selected;
    private boolean hovered;
    private boolean focused;

    public OptionCard(int index, String optionText, Consumer<OptionCard> onSelect) {
        super(new BorderLayout());
        this.index = index;
        this.optionText = optionText;
        this.onSelect = onSelect;
        setOpaque(false);
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBorder(BorderFactory.createEmptyBorder(14, 58, 14, 18));
        setPreferredSize(new Dimension(420, 58));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        setMinimumSize(new Dimension(120, 58));

        textLabel = new JLabel(optionText);
        textLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        textLabel.setForeground(Theme.TEXT);
        textLabel.setToolTipText(optionText);
        add(textLabel, BorderLayout.CENTER);

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hovered = true;
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hovered = false;
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                requestFocusInWindow();
                select();
            }
        };
        addMouseListener(mouseHandler);
        textLabel.addMouseListener(mouseHandler);
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                focused = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                focused = false;
                repaint();
            }
        });

        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "selectOption");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "selectOption");
        getActionMap().put("selectOption", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                select();
            }
        });
    }

    private void select() {
        onSelect.accept(this);
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        textLabel.setForeground(selected ? Theme.TEXT : Theme.TEXT);
        repaint();
    }

    public boolean isSelected() {
        return selected;
    }

    public int getIndex() {
        return index;
    }

    public String getOptionText() {
        return optionText;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        Graphics2D g2 = (Graphics2D) graphics.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth();
            int height = getHeight();
            int arc = 28;

            Color fill = Theme.CARD;
            Color border = Theme.BORDER;
            if (hovered) {
                fill = Theme.CARD_ALT;
                border = Theme.BORDER_LIGHT;
            }
            if (selected) {
                fill = new Color(0x22262B);
                border = Theme.TEXT_MUTED;
            }
            if (focused) {
                border = Theme.TEXT_SECONDARY;
            }

            g2.setColor(fill);
            g2.fillRoundRect(1, 1, width - 2, height - 2, arc, arc);
            g2.setColor(border);
            g2.drawRoundRect(1, 1, width - 3, height - 3, arc, arc);

            int diameter = 24;
            int x = 20;
            int y = (height - diameter) / 2;
            g2.setColor(selected ? Theme.TEXT_SECONDARY : Theme.BUTTON);
            g2.fillOval(x, y, diameter, diameter);
            g2.setColor(border);
            g2.drawOval(x, y, diameter, diameter);

            String letter = String.valueOf(LETTERS[index]);
            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
            g2.setColor(selected ? Theme.BACKGROUND : Theme.TEXT_SECONDARY);
            FontMetrics metrics = g2.getFontMetrics();
            int textX = x + (diameter - metrics.stringWidth(letter)) / 2;
            int textY = y + (diameter - metrics.getHeight()) / 2 + metrics.getAscent();
            g2.drawString(letter, textX, textY);
        } finally {
            g2.dispose();
        }
        super.paintComponent(graphics);
    }
}
