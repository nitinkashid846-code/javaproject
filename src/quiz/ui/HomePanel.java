package quiz.ui;

import quiz.model.Level;
import quiz.service.HistoryService;
import quiz.service.QuizService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.EnumMap;
import java.util.Map;

/** Home screen: level selection, session status and navigation. */
public final class HomePanel extends JPanel {
    public interface Listener {
        void onStartQuiz(Level level);

        void onHighScores();

        void onHistory();

        void onResetSession();
    }

    private final Listener listener;
    private final Map<Level, RoundedButton> levelButtons = new EnumMap<>(Level.class);
    private RoundedButton startButton;
    private RoundedButton highScoresButton;
    private RoundedButton historyButton;
    private RoundedButton resetButton;
    private javax.swing.JLabel availabilityLabel;
    private javax.swing.JLabel selectedDescription;
    private javax.swing.JLabel usedValue;
    private javax.swing.JLabel remainingValue;
    private javax.swing.JLabel historyValue;
    private JPanel completionBanner;
    private RoundedProgressBar sessionProgress;

    private Level selectedLevel = Level.MIXED;

    public HomePanel(Listener listener) {
        super(new BorderLayout(0, 24));
        this.listener = listener;
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(34, 42, 30, 42));

        add(buildHeader(), BorderLayout.NORTH);

        JPanel mainRow = new JPanel(new GridBagLayout());
        mainRow.setOpaque(false);

        RoundedPanel quizCard = buildQuizCard();
        RoundedPanel statsCard = buildStatsCard();

        GridBagConstraints constraints = new GridBagConstraints();
        constraints.gridy = 0;
        constraints.fill = GridBagConstraints.BOTH;
        constraints.weighty = 1.0;
        constraints.gridx = 0;
        constraints.weightx = 0.68;
        constraints.insets = new Insets(0, 0, 0, 16);
        mainRow.add(quizCard, constraints);

        constraints.gridx = 1;
        constraints.weightx = 0.32;
        constraints.insets = new Insets(0, 0, 0, 0);
        mainRow.add(statsCard, constraints);

        add(mainRow, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        javax.swing.JLabel rule = Theme.label(
                "10 questions per quiz   /   no repeats in this session   /   history kept in memory",
                Theme.FONT_SMALL, Theme.TEXT_MUTED);
        footer.add(rule, BorderLayout.WEST);
        javax.swing.JLabel local = Theme.label("100% offline", Theme.FONT_SMALL, Theme.TEXT_MUTED);
        footer.add(local, BorderLayout.EAST);
        add(footer, BorderLayout.SOUTH);

        updateLevelSelection();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titles = new JPanel();
        titles.setOpaque(false);
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));

        javax.swing.JLabel eyebrow = Theme.label("OFFLINE PRACTICE", Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        javax.swing.JLabel title = Theme.label("Java Quiz Platform", Theme.FONT_TITLE, Theme.TEXT);
        javax.swing.JLabel subtitle = Theme.label(
                "Sharpen your Java knowledge with focused, local practice.",
                Theme.FONT_BODY, Theme.TEXT_SECONDARY);
        titles.add(eyebrow);
        titles.add(Box.createVerticalStrut(5));
        titles.add(title);
        titles.add(Box.createVerticalStrut(4));
        titles.add(subtitle);
        header.add(titles, BorderLayout.WEST);

        RoundedPanel offlineBadge = new RoundedPanel(null, 20, Theme.CARD, Theme.BORDER);
        offlineBadge.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        offlineBadge.add(Theme.label("200 QUESTIONS", Theme.FONT_SMALL, Theme.TEXT_SECONDARY));
        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        badgeWrap.setOpaque(false);
        badgeWrap.add(offlineBadge);
        header.add(badgeWrap, BorderLayout.EAST);
        return header;
    }

    private RoundedPanel buildQuizCard() {
        RoundedPanel card = new RoundedPanel(null, 18, Theme.CARD, Theme.BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(26, 28, 26, 28));

        javax.swing.JLabel heading = Theme.label("Start a quiz", Theme.FONT_HEADING, Theme.TEXT);
        heading.setAlignmentX(LEFT_ALIGNMENT);
        card.add(heading);
        card.add(Box.createVerticalStrut(5));

        javax.swing.JLabel intro = Theme.label(
                "Pick a difficulty, then answer 10 randomly selected questions.",
                Theme.FONT_BODY, Theme.TEXT_SECONDARY);
        intro.setAlignmentX(LEFT_ALIGNMENT);
        card.add(intro);
        card.add(Box.createVerticalStrut(22));

        javax.swing.JLabel levelLabel = Theme.label("DIFFICULTY", Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        levelLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(levelLabel);
        card.add(Box.createVerticalStrut(9));

        JPanel levels = new JPanel(new GridLayout(1, 4, 9, 0));
        levels.setOpaque(false);
        levels.setAlignmentX(LEFT_ALIGNMENT);
        levels.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        for (Level level : new Level[]{Level.MIXED, Level.BASIC, Level.INTERMEDIATE, Level.ADVANCED}) {
            RoundedButton button = new RoundedButton(level.getDisplayName(), false, 12);
            button.setPreferredSize(new Dimension(120, 44));
            button.addActionListener(e -> selectLevel(level));
            levelButtons.put(level, button);
            levels.add(button);
        }
        card.add(levels);
        card.add(Box.createVerticalStrut(10));

        selectedDescription = Theme.label("", Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        selectedDescription.setAlignmentX(LEFT_ALIGNMENT);
        card.add(selectedDescription);

        JPanel completion = new RoundedPanel(null, 12, new Color(0x202428), Theme.BORDER);
        completion.setLayout(new BorderLayout());
        completion.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        completion.setMaximumSize(new Dimension(Integer.MAX_VALUE, 62));
        completion.setAlignmentX(LEFT_ALIGNMENT);
        completion.add(Theme.label("All questions completed", Theme.FONT_BODY_BOLD, Theme.TEXT),
                BorderLayout.NORTH);
        completion.add(Theme.label(
                "Start a new session to use the full bank again.",
                Theme.FONT_SMALL, Theme.TEXT_SECONDARY), BorderLayout.SOUTH);
        completion.setVisible(false);
        completionBanner = completion;
        card.add(Box.createVerticalStrut(12));
        card.add(completion);

        card.add(Box.createVerticalStrut(20));

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actions.setOpaque(false);
        actions.setAlignmentX(LEFT_ALIGNMENT);
        startButton = new RoundedButton("Start Quiz", true);
        startButton.setPreferredSize(new Dimension(146, 46));
        startButton.addActionListener(e -> listener.onStartQuiz(selectedLevel));
        actions.add(startButton);
        actions.add(Box.createHorizontalStrut(8));

        highScoresButton = new RoundedButton("High Scores", false);
        highScoresButton.setPreferredSize(new Dimension(128, 46));
        highScoresButton.addActionListener(e -> listener.onHighScores());
        actions.add(highScoresButton);
        actions.add(Box.createHorizontalStrut(8));

        historyButton = new RoundedButton("History", false);
        historyButton.setPreferredSize(new Dimension(100, 46));
        historyButton.addActionListener(e -> listener.onHistory());
        actions.add(historyButton);
        actions.add(Box.createHorizontalStrut(8));

        resetButton = new RoundedButton("Reset Session", false);
        resetButton.setPreferredSize(new Dimension(142, 46));
        resetButton.addActionListener(e -> listener.onResetSession());
        actions.add(resetButton);
        card.add(actions);

        card.add(Box.createVerticalGlue());

        availabilityLabel = Theme.label("", Theme.FONT_SMALL, Theme.TEXT_MUTED);
        availabilityLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(availabilityLabel);
        return card;
    }

    private RoundedPanel buildStatsCard() {
        RoundedPanel card = new RoundedPanel(null, 18, Theme.CARD, Theme.BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(26, 24, 24, 24));

        javax.swing.JLabel heading = Theme.label("This session", Theme.FONT_HEADING, Theme.TEXT);
        heading.setAlignmentX(LEFT_ALIGNMENT);
        card.add(heading);
        card.add(Box.createVerticalStrut(4));
        javax.swing.JLabel sub = Theme.label("Questions are reserved as you play.", Theme.FONT_SMALL,
                Theme.TEXT_SECONDARY);
        sub.setAlignmentX(LEFT_ALIGNMENT);
        card.add(sub);
        card.add(Box.createVerticalStrut(24));

        usedValue = Theme.label("0 / 200", new java.awt.Font(java.awt.Font.SANS_SERIF,
                java.awt.Font.BOLD, 38), Theme.TEXT);
        usedValue.setAlignmentX(LEFT_ALIGNMENT);
        card.add(usedValue);

        javax.swing.JLabel usedCaption = Theme.label("questions used", Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        usedCaption.setAlignmentX(LEFT_ALIGNMENT);
        card.add(usedCaption);
        card.add(Box.createVerticalStrut(14));

        sessionProgress = new RoundedProgressBar();
        sessionProgress.setAlignmentX(LEFT_ALIGNMENT);
        card.add(sessionProgress);

        card.add(Box.createVerticalStrut(18));
        card.add(separator());
        card.add(Box.createVerticalStrut(16));

        JPanel remainingRow = new JPanel(new BorderLayout());
        remainingRow.setOpaque(false);
        remainingRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        remainingRow.setAlignmentX(LEFT_ALIGNMENT);
        remainingRow.add(Theme.label("Remaining", Theme.FONT_BODY, Theme.TEXT_SECONDARY), BorderLayout.WEST);
        remainingValue = Theme.label("200", Theme.FONT_BODY_BOLD, Theme.TEXT);
        remainingValue.setHorizontalAlignment(SwingConstants.RIGHT);
        remainingRow.add(remainingValue, BorderLayout.EAST);
        card.add(remainingRow);

        card.add(Box.createVerticalStrut(10));
        JPanel quizRow = new JPanel(new BorderLayout());
        quizRow.setOpaque(false);
        quizRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        quizRow.setAlignmentX(LEFT_ALIGNMENT);
        quizRow.add(Theme.label("Quiz size", Theme.FONT_BODY, Theme.TEXT_SECONDARY), BorderLayout.WEST);
        quizRow.add(Theme.label("10", Theme.FONT_BODY_BOLD, Theme.TEXT), BorderLayout.EAST);
        card.add(quizRow);

        card.add(Box.createVerticalStrut(10));
        JPanel historyRow = new JPanel(new BorderLayout());
        historyRow.setOpaque(false);
        historyRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        historyRow.setAlignmentX(LEFT_ALIGNMENT);
        historyRow.add(Theme.label("History", Theme.FONT_BODY, Theme.TEXT_SECONDARY), BorderLayout.WEST);
        historyValue = Theme.label("0 quizzes", Theme.FONT_BODY_BOLD, Theme.TEXT);
        historyValue.setHorizontalAlignment(SwingConstants.RIGHT);
        historyRow.add(historyValue, BorderLayout.EAST);
        card.add(historyRow);

        card.add(Box.createVerticalGlue());
        card.add(separator());
        card.add(Box.createVerticalStrut(14));

        javax.swing.JLabel note = Theme.label(
                "High scores are saved. Session history lives in memory only.",
                Theme.FONT_SMALL, Theme.TEXT_MUTED);
        note.setAlignmentX(LEFT_ALIGNMENT);
        card.add(note);
        return card;
    }

    private JPanel separator() {
        JPanel line = new JPanel();
        line.setBackground(Theme.BORDER);
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        line.setPreferredSize(new Dimension(1, 1));
        line.setAlignmentX(LEFT_ALIGNMENT);
        return line;
    }

    private void selectLevel(Level level) {
        selectedLevel = level;
        updateLevelSelection();
    }

    private void updateLevelSelection() {
        for (Map.Entry<Level, RoundedButton> entry : levelButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey() == selectedLevel);
        }
        if (selectedDescription != null) {
            selectedDescription.setText(switch (selectedLevel) {
                case MIXED -> "Questions are drawn from every topic and difficulty.";
                case BASIC -> "Core syntax, objects, strings, arrays and the essentials.";
                case INTERMEDIATE -> "Collections, generics, files, threads and streams.";
                case ADVANCED -> "JVM internals, memory, concurrency and deeper language rules.";
            });
        }
    }

    /** Refreshes counts, progress, history and the completed-session state. */
    public void refresh(QuizService service, HistoryService history) {
        int used = service.usedTotal();
        int total = service.totalQuestions();
        int remaining = service.remainingTotal();
        boolean complete = service.isSessionComplete();
        int historySize = history.size();

        usedValue.setText(used + " / " + total);
        remainingValue.setText(String.valueOf(remaining));
        historyValue.setText(historySize + (historySize == 1 ? " quiz" : " quizzes"));
        sessionProgress.setProgress(total == 0 ? 0 : used / (double) total);
        startButton.setText(complete ? "Start New Session" : "Start Quiz");
        completionBanner.setVisible(complete);
        resetButton.setEnabled(used > 0 || historySize > 0);
        historyButton.setEnabled(true);

        availabilityLabel.setText("Unused  /  Mixed " + service.remaining(Level.MIXED)
                + "   Basic " + service.remaining(Level.BASIC)
                + "   Intermediate " + service.remaining(Level.INTERMEDIATE)
                + "   Advanced " + service.remaining(Level.ADVANCED));

        int forLevel = service.remaining(selectedLevel);
        if (!complete && selectedLevel != Level.MIXED && forLevel < QuizService.QUESTIONS_PER_QUIZ) {
            availabilityLabel.setForeground(Theme.INCORRECT);
            availabilityLabel.setText(availabilityLabel.getText()
                    + "   /   not enough " + selectedLevel.getDisplayName() + " questions for a full quiz");
        } else {
            availabilityLabel.setForeground(Theme.TEXT_MUTED);
        }
        highScoresButton.setEnabled(true);
    }

    public Level getSelectedLevel() {
        return selectedLevel;
    }
}
