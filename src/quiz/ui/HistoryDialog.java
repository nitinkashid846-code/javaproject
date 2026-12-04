package quiz.ui;

import quiz.model.HistoryEntry;
import quiz.service.HistoryService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

/** Modal browser for the in-memory history of completed quizzes. */
public final class HistoryDialog extends JDialog {
    public HistoryDialog(JFrame owner, HistoryService historyService) {
        super(owner, "Session History", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(740, 620);
        setMinimumSize(new Dimension(620, 480));
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 22, 28));
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildBody(historyService), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel note = Theme.label("In-memory only  /  reset or close the app to clear it",
                Theme.FONT_SMALL, Theme.TEXT_MUTED);
        footer.add(note, BorderLayout.WEST);

        RoundedButton close = new RoundedButton("Close", true);
        close.setPreferredSize(new Dimension(110, 44));
        close.addActionListener(e -> dispose());
        JPanel closeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        closeWrap.setOpaque(false);
        closeWrap.add(close);
        footer.add(closeWrap, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel eyebrow = Theme.label("THIS SESSION", Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        JLabel title = Theme.label("Quiz History", Theme.FONT_HEADING, Theme.TEXT);
        JLabel subtitle = Theme.label("Every completed quiz in this app session.",
                Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        eyebrow.setAlignmentX(LEFT_ALIGNMENT);
        title.setAlignmentX(LEFT_ALIGNMENT);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);
        titles.add(eyebrow);
        titles.add(Box.createVerticalStrut(4));
        titles.add(title);
        titles.add(Box.createVerticalStrut(3));
        titles.add(subtitle);
        header.add(titles, BorderLayout.WEST);
        return header;
    }

    private JPanel buildBody(HistoryService historyService) {
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);

        body.add(buildSummary(historyService), BorderLayout.NORTH);

        List<HistoryEntry> entries = historyService.newestFirst(50);
        VerticalScrollPanel list = new VerticalScrollPanel(null);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        if (entries.isEmpty()) {
            RoundedPanel empty = new RoundedPanel(new BorderLayout(), 14, Theme.CARD, Theme.BORDER);
            empty.setBorder(BorderFactory.createEmptyBorder(28, 22, 28, 22));
            empty.add(Theme.label("No quizzes completed in this session yet.",
                    Theme.FONT_BODY, Theme.TEXT_SECONDARY), BorderLayout.WEST);
            empty.setAlignmentX(LEFT_ALIGNMENT);
            list.add(empty);
        } else {
            for (int i = 0; i < entries.size(); i++) {
                RoundedPanel row = historyRow(entries.get(i));
                row.setAlignmentX(LEFT_ALIGNMENT);
                list.add(row);
                if (i < entries.size() - 1) {
                    list.add(Box.createVerticalStrut(8));
                }
            }
        }

        JScrollPane scroll = Theme.scrollPane(list);
        body.add(scroll, BorderLayout.CENTER);
        return body;
    }

    private RoundedPanel buildSummary(HistoryService historyService) {
        RoundedPanel summary = new RoundedPanel(new GridLayout(1, 3, 14, 0), 14, Theme.CARD, Theme.BORDER);
        summary.setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));

        summary.add(stat(String.valueOf(historyService.size()), "quizzes completed"));
        summary.add(stat(historyService.bestScore() + " / 10", "best score"));
        summary.add(stat(String.format("%.0f%%", historyService.averagePercentage()), "average accuracy"));
        return summary;
    }

    private JPanel stat(String value, String caption) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel valueLabel = Theme.label(value, new Font(Font.SANS_SERIF, Font.BOLD, 24), Theme.TEXT);
        valueLabel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(valueLabel);
        JLabel captionLabel = Theme.label(caption, Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        captionLabel.setAlignmentX(LEFT_ALIGNMENT);
        panel.add(captionLabel);
        return panel;
    }

    private RoundedPanel historyRow(HistoryEntry entry) {
        RoundedPanel row = new RoundedPanel(new BorderLayout(16, 0), 12, Theme.CARD, Theme.BORDER);
        row.setBorder(BorderFactory.createEmptyBorder(13, 16, 13, 16));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));

        JLabel number = Theme.label("#" + String.format("%02d", entry.getNumber()),
                new Font(Font.SANS_SERIF, Font.BOLD, 16), Theme.TEXT_MUTED);
        number.setPreferredSize(new Dimension(44, 30));
        row.add(number, BorderLayout.WEST);

        JPanel middle = new JPanel();
        middle.setOpaque(false);
        middle.setLayout(new BoxLayout(middle, BoxLayout.Y_AXIS));
        JLabel result = Theme.label(entry.getScore() + " / " + entry.getTotal(),
                new Font(Font.SANS_SERIF, Font.BOLD, 18), Theme.TEXT);
        result.setAlignmentX(LEFT_ALIGNMENT);
        middle.add(result);
        JLabel level = Theme.label(entry.getLevel().getDisplayName().toUpperCase(),
                Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        level.setAlignmentX(LEFT_ALIGNMENT);
        middle.add(level);
        row.add(middle, BorderLayout.CENTER);

        JLabel date = Theme.label(entry.getDisplayTimestamp(), Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        row.add(date, BorderLayout.EAST);
        return row;
    }
}
