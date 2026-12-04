package quiz.ui;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Font;

/** Central dark palette, fonts and Swing look-and-feel defaults. */
public final class Theme {
    public static final Color BACKGROUND = new Color(0x0B0E0F);
    public static final Color CARD = new Color(0x191B1F);
    public static final Color CARD_ALT = new Color(0x1F2226);
    public static final Color BUTTON = new Color(0x24272C);
    public static final Color BUTTON_HOVER = new Color(0x2B2F35);
    public static final Color BORDER = new Color(0x35383E);
    public static final Color BORDER_LIGHT = new Color(0x4A4F57);
    public static final Color TEXT = new Color(0xE6E6E6);
    public static final Color TEXT_SECONDARY = new Color(0x9CA3AF);
    public static final Color TEXT_MUTED = new Color(0x6B7280);
    public static final Color CORRECT = new Color(0x8BAF97);
    public static final Color INCORRECT = new Color(0xB98585);
    public static final Color TRANSPARENT = new Color(0, 0, 0, 0);

    public static final Font FONT_BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    public static final Font FONT_BODY_BOLD = new Font(Font.SANS_SERIF, Font.BOLD, 14);
    public static final Font FONT_SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    public static final Font FONT_TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 38);
    public static final Font FONT_HEADING = new Font(Font.SANS_SERIF, Font.BOLD, 22);
    public static final Font FONT_QUESTION = new Font(Font.SANS_SERIF, Font.BOLD, 20);
    public static final Font FONT_SCORE = new Font(Font.SANS_SERIF, Font.BOLD, 48);

    private Theme() {
    }

    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception ignored) {
            // The cross-platform look-and-feel is always present; continue with defaults if not.
        }

        UIManager.put("control", BACKGROUND);
        UIManager.put("info", CARD);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("Viewport.background", BACKGROUND);
        UIManager.put("ScrollPane.background", BACKGROUND);
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", FONT_BODY);
        UIManager.put("Button.foreground", TEXT);
        UIManager.put("Button.background", BUTTON);
        UIManager.put("Button.select", BUTTON_HOVER);
        UIManager.put("Button.font", FONT_BODY_BOLD);
        UIManager.put("TextArea.background", CARD);
        UIManager.put("TextArea.foreground", TEXT);
        UIManager.put("TextArea.caretForeground", TEXT);
        UIManager.put("TextArea.font", FONT_BODY);
        UIManager.put("TextField.background", BUTTON);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.caretForeground", TEXT);
        UIManager.put("TextField.border", BorderFactory.createEmptyBorder(8, 10, 8, 10));
        UIManager.put("OptionPane.background", CARD);
        UIManager.put("OptionPane.messageForeground", TEXT);
        UIManager.put("OptionPane.messageFont", FONT_BODY);
        UIManager.put("OptionPane.buttonFont", FONT_BODY_BOLD);
        UIManager.put("OptionPane.border", new EmptyBorder(14, 14, 14, 14));
        UIManager.put("ToolTip.background", CARD_ALT);
        UIManager.put("ToolTip.foreground", TEXT);
        UIManager.put("ToolTip.border", BorderFactory.createLineBorder(BORDER));
        UIManager.put("ScrollBar.width", 10);
        UIManager.put("ScrollBar.background", BACKGROUND);
        UIManager.put("ScrollBar.track", BACKGROUND);
        UIManager.put("ScrollBar.thumb", BORDER);
        UIManager.put("ScrollBar.thumbDarkShadow", BACKGROUND);
        UIManager.put("ScrollBar.thumbHighlight", BORDER_LIGHT);
        UIManager.put("ScrollBar.thumbShadow", BORDER);
        UIManager.put("ProgressBar.background", BUTTON);
        UIManager.put("ProgressBar.foreground", TEXT_SECONDARY);
        UIManager.put("OptionPane.yesButtonText", "Yes");
        UIManager.put("OptionPane.noButtonText", "No");
        UIManager.put("OptionPane.okButtonText", "OK");
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static JTextArea textBlock(String text, Font font, Color color, int rows) {
        JTextArea area = new JTextArea(text);
        area.setFont(font);
        area.setForeground(color);
        area.setOpaque(false);
        area.setEditable(false);
        area.setFocusable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setRows(rows);
        area.setBorder(BorderFactory.createEmptyBorder());
        area.setCursor(null);
        return area;
    }

    public static JScrollPane scrollPane(JComponent content) {
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setBackground(BACKGROUND);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        scroll.getHorizontalScrollBar().setUnitIncrement(18);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        return scroll;
    }

    public static EmptyBorder padding(int top, int left, int bottom, int right) {
        return new EmptyBorder(top, left, bottom, right);
    }
}
