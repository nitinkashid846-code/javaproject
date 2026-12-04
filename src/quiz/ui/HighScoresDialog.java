package quiz.ui;

import quiz.data.DataException;
import quiz.data.ScoreRepository;
import quiz.model.ScoreRecord;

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
import java.util.Comparator;
import java.util.List;

/** Modal high-score browser. Damaged score lines are skipped with a visible warning. */
public final class HighScoresDialog extends JDialog {
    public HighScoresDialog(JFrame owner, ScoreRepository repository) {
        super(owner, "High Scores", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(720, 600);
        setMinimumSize(new Dimension(600, 460));
        setLocationRelativeTo(owner);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(BorderFactory.createEmptyBorder(24, 28, 22, 28));
        setContentPane(root);

        root.add(buildHeader(), BorderLayout.NORTH);
        root.add(buildContent(repository), BorderLayout.CENTER);

        RoundedButton close = new RoundedButton("Close", true);
        close.setPreferredSize(new Dimension(110, 44));
        close.addActionListener(e -> dispose());
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        footer.add(close);
        root.add(footer, BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel eyebrow = Theme.label("LOCAL RECORDS", Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        JLabel title = Theme.label("High Scores", Theme.FONT_HEADING, Theme.TEXT);
        JLabel subtitle = Theme.label("Your best results on this device.", Theme.FONT_SMALL,
                Theme.TEXT_SECONDARY);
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

    private JPanel buildContent(ScoreRepository repository) {
        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setOpaque(false);

        List<ScoreRecord> scores = List.of();
        String error = null;
        int skipped = 0;
        try {
            ScoreRepository.LoadResult loaded = repository.load();
            skipped = loaded.skippedLines();
            scores = loaded.scores().stream()
                    .sorted(Comparator.comparingInt(ScoreRecord::getScore).reversed()
                            .thenComparing(ScoreRecord::getTimestamp, Comparator.reverseOrder()))
                    .limit(30)
                    .toList();
        } catch (DataException e) {
            error = e.getMessage().replace('\n', ' ');
        }

        if (error != null) {
            JLabel warning = Theme.label("Could not read scores: " + error, Theme.FONT_SMALL, Theme.INCORRECT);
            wrapper.add(warning, BorderLayout.NORTH);
        } else if (skipped > 0) {
            JLabel warning = Theme.label(skipped + " damaged score entr"
                    + (skipped == 1 ? "y was" : "ies were") + " skipped.",
                    Theme.FONT_SMALL, Theme.INCORRECT);
            wrapper.add(warning, BorderLayout.NORTH);
        }

        VerticalScrollPanel list = new VerticalScrollPanel(null);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        if (scores.isEmpty()) {
            RoundedPanel empty = new RoundedPanel(null, 14, Theme.CARD, Theme.BORDER);
            empty.setLayout(new BorderLayout());
            empty.setBorder(BorderFactory.createEmptyBorder(28, 22, 28, 22));
            empty.add(Theme.label("No scores yet. Finish a quiz to see it here.",
                    Theme.FONT_BODY, Theme.TEXT_SECONDARY), BorderLayout.WEST);
            empty.setAlignmentX(LEFT_ALIGNMENT);
            list.add(empty);
        } else {
            for (int i = 0; i < scores.size(); i++) {
                RoundedPanel row = scoreRow(i + 1, scores.get(i));
                row.setAlignmentX(LEFT_ALIGNMENT);
                list.add(row);
                if (i < scores.size() - 1) {
                    list.add(Box.createVerticalStrut(8));
                }
            }
        }

        JScrollPane scroll = Theme.scrollPane(list);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    private RoundedPanel scoreRow(int rank, ScoreRecord score) {
        RoundedPanel row = new RoundedPanel(new BorderLayout(16, 0), 12, Theme.CARD, Theme.BORDER);
        row.setBorder(BorderFactory.createEmptyBorder(13, 16, 13, 16));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));

        JLabel rankLabel = Theme.label(String.format("%02d", rank), new Font(Font.SANS_SERIF, Font.BOLD, 16),
                Theme.TEXT_MUTED);
        rankLabel.setPreferredSize(new Dimension(34, 30));
        row.add(rankLabel, BorderLayout.WEST);

        JPanel middle = new JPanel();
        middle.setOpaque(false);
        middle.setLayout(new BoxLayout(middle, BoxLayout.Y_AXIS));
        JLabel result = Theme.label(score.getScore() + " / " + score.getTotal(),
                new Font(Font.SANS_SERIF, Font.BOLD, 18), Theme.TEXT);
        result.setAlignmentX(LEFT_ALIGNMENT);
        middle.add(result);
        JLabel level = Theme.label(score.getLevel().getDisplayName().toUpperCase(),
                Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        level.setAlignmentX(LEFT_ALIGNMENT);
        middle.add(level);
        row.add(middle, BorderLayout.CENTER);

        JLabel date = Theme.label(score.getDisplayTimestamp(), Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        row.add(date, BorderLayout.EAST);
        return row;
    }
}
