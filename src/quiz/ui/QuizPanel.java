package quiz.ui;

import quiz.model.Level;
import quiz.model.QuizQuestion;
import quiz.service.QuizService;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** One 10-question quiz, with shuffled questions and shuffled options. */
public final class QuizPanel extends JPanel {
    public interface Listener {
        void onFinished(List<Integer> selectedAnswers);
    }

    private final List<QuizQuestion> quiz;
    private final Level selectionLevel;
    private final Listener listener;
    private final List<Integer> selectedAnswers;
    private final List<OptionCard> optionCards = new ArrayList<>();

    private final JLabel counterLabel;
    private final JLabel metaLabel;
    private final JTextArea promptArea;
    private final JPanel optionsPanel;
    private final RoundedProgressBar progressBar;
    private final RoundedButton nextButton;
    private final JLabel hintLabel;

    private int currentIndex;
    private int selectedOptionIndex = -1;
    private boolean finished;

    public QuizPanel(List<QuizQuestion> quiz, Level selectionLevel, Listener listener) {
        super(new BorderLayout(0, 18));
        if (quiz.size() != QuizService.QUESTIONS_PER_QUIZ) {
            throw new IllegalArgumentException("A quiz panel needs exactly "
                    + QuizService.QUESTIONS_PER_QUIZ + " questions");
        }
        this.quiz = List.copyOf(quiz);
        this.selectionLevel = selectionLevel;
        this.listener = listener;
        this.selectedAnswers = new ArrayList<>(Collections.nCopies(quiz.size(), -1));

        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(28, 42, 28, 42));

        counterLabel = Theme.label("", Theme.FONT_BODY_BOLD, Theme.TEXT);
        metaLabel = Theme.label("", Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        hintLabel = Theme.label("Select one answer to continue.", Theme.FONT_SMALL, Theme.TEXT_MUTED);
        progressBar = new RoundedProgressBar();
        progressBar.setPreferredSize(new Dimension(200, 10));

        add(buildTop(), BorderLayout.NORTH);

        RoundedPanel card = new RoundedPanel(null, 18, Theme.CARD, Theme.BORDER);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(26, 30, 26, 30));

        JLabel topicLabel = Theme.label("QUESTION", Theme.FONT_SMALL, Theme.TEXT_MUTED);
        topicLabel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(topicLabel);
        card.add(Box.createVerticalStrut(8));

        promptArea = Theme.textBlock("", Theme.FONT_QUESTION, Theme.TEXT, 2);
        promptArea.setAlignmentX(LEFT_ALIGNMENT);
        promptArea.setMaximumSize(new Dimension(Integer.MAX_VALUE, 74));
        card.add(promptArea);
        card.add(Box.createVerticalStrut(18));

        JPanel line = new JPanel();
        line.setBackground(Theme.BORDER);
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        line.setPreferredSize(new Dimension(1, 1));
        line.setAlignmentX(LEFT_ALIGNMENT);
        card.add(line);
        card.add(Box.createVerticalStrut(18));

        optionsPanel = new JPanel();
        optionsPanel.setOpaque(false);
        optionsPanel.setLayout(new BoxLayout(optionsPanel, BoxLayout.Y_AXIS));
        optionsPanel.setAlignmentX(LEFT_ALIGNMENT);
        card.add(optionsPanel);

        add(card, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(hintLabel, BorderLayout.WEST);
        nextButton = new RoundedButton("Next", true);
        nextButton.setPreferredSize(new Dimension(124, 46));
        nextButton.setEnabled(false);
        nextButton.addActionListener(e -> advance());
        JPanel buttonWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonWrap.setOpaque(false);
        buttonWrap.add(nextButton);
        bottom.add(buttonWrap, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        installKeyboardShortcuts();
        showQuestion();
    }

    private JPanel buildTop() {
        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);

        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(counterLabel, BorderLayout.WEST);

        RoundedPanel levelPill = new RoundedPanel(null, 16, Theme.CARD, Theme.BORDER);
        levelPill.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        levelPill.add(metaLabel);
        JPanel pillWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        pillWrap.setOpaque(false);
        pillWrap.add(levelPill);
        row.add(pillWrap, BorderLayout.EAST);

        top.add(row, BorderLayout.NORTH);
        top.add(progressBar, BorderLayout.SOUTH);
        return top;
    }

    private void showQuestion() {
        QuizQuestion question = quiz.get(currentIndex);
        counterLabel.setText("Question " + (currentIndex + 1) + " of " + quiz.size());
        metaLabel.setText(question.getSource().getLevel().getDisplayName().toUpperCase()
                + "  /  " + question.getSource().getTopic().toUpperCase());
        promptArea.setText(question.getSource().getPrompt());
        promptArea.setCaretPosition(0);
        progressBar.setProgress((currentIndex + 1) / (double) quiz.size());

        selectedOptionIndex = -1;
        optionCards.clear();
        optionsPanel.removeAll();
        for (int i = 0; i < question.getOptions().size(); i++) {
            OptionCard option = new OptionCard(i, question.getOptions().get(i), this::selectOption);
            option.setAlignmentX(LEFT_ALIGNMENT);
            optionCards.add(option);
            optionsPanel.add(option);
            if (i < question.getOptions().size() - 1) {
                optionsPanel.add(Box.createVerticalStrut(10));
            }
        }
        nextButton.setText(currentIndex == quiz.size() - 1 ? "Finish" : "Next");
        nextButton.setEnabled(false);
        hintLabel.setText("Select one answer to continue.");
        hintLabel.setForeground(Theme.TEXT_MUTED);
        if (selectionLevel != null) {
            setToolTipText("Level selection: " + selectionLevel.getDisplayName());
        }
        optionsPanel.revalidate();
        optionsPanel.repaint();
        revalidate();
        repaint();
    }

    private void selectOption(OptionCard chosen) {
        selectedOptionIndex = chosen.getIndex();
        for (OptionCard option : optionCards) {
            option.setSelected(option == chosen);
        }
        nextButton.setEnabled(true);
        hintLabel.setText("Press Next when you are ready.");
        hintLabel.setForeground(Theme.TEXT_SECONDARY);
    }

    private void advance() {
        if (finished || selectedOptionIndex < 0) {
            return;
        }
        selectedAnswers.set(currentIndex, selectedOptionIndex);
        if (currentIndex < quiz.size() - 1) {
            currentIndex++;
            showQuestion();
            return;
        }

        finished = true;
        nextButton.setEnabled(false);
        listener.onFinished(List.copyOf(selectedAnswers));
    }

    private void installKeyboardShortcuts() {
        for (int i = 0; i < 4; i++) {
            final int optionIndex = i;
            getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                    KeyStroke.getKeyStroke(KeyEvent.VK_1 + i, 0), "choose" + i);
            getActionMap().put("choose" + i, new AbstractAction() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    if (!finished && optionIndex < optionCards.size()) {
                        selectOption(optionCards.get(optionIndex));
                    }
                }
            });
        }
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "nextQuestion");
        getActionMap().put("nextQuestion", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (nextButton.isEnabled()) {
                    advance();
                }
            }
        });
    }
}
