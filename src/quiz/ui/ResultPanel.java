package quiz.ui;

import quiz.model.QuestionResult;
import quiz.model.QuizQuestion;
import quiz.model.QuizResult;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

/** Result screen with score, answer review and explanations. */
public final class ResultPanel extends JPanel {
    public interface Listener {
        void onNextQuiz();

        void onHome();

        void onNewSession();
    }

    private final QuizResult result;
    private final boolean sessionComplete;
    private final Listener listener;

    public ResultPanel(QuizResult result, boolean sessionComplete, String saveError, Listener listener) {
        super(new BorderLayout(0, 18));
        this.result = result;
        this.sessionComplete = sessionComplete;
        this.listener = listener;

        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(28, 42, 26, 42));

        add(buildHeader(saveError), BorderLayout.NORTH);
        add(buildReview(), BorderLayout.CENTER);
        add(buildFooter(saveError), BorderLayout.SOUTH);
    }

    private JPanel buildHeader(String saveError) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(20, 10), 18, Theme.CARD, Theme.BORDER);
        card.setBorder(BorderFactory.createEmptyBorder(22, 26, 20, 26));

        JPanel scoreBlock = new JPanel();
        scoreBlock.setOpaque(false);
        scoreBlock.setLayout(new BoxLayout(scoreBlock, BoxLayout.Y_AXIS));
        JLabel score = Theme.label(result.getScore() + " / " + result.getTotal(), Theme.FONT_SCORE, Theme.TEXT);
        score.setAlignmentX(LEFT_ALIGNMENT);
        scoreBlock.add(score);
        JLabel scoreCaption = Theme.label("correct answers", Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
        scoreCaption.setAlignmentX(LEFT_ALIGNMENT);
        scoreBlock.add(scoreCaption);
        card.add(scoreBlock, BorderLayout.WEST);

        JPanel messageBlock = new JPanel();
        messageBlock.setOpaque(false);
        messageBlock.setLayout(new BoxLayout(messageBlock, BoxLayout.Y_AXIS));
        JLabel level = Theme.label(result.getLevel().getDisplayName().toUpperCase()
                + "  /  QUIZ COMPLETE", Theme.FONT_SMALL, Theme.TEXT_MUTED);
        level.setAlignmentX(LEFT_ALIGNMENT);
        messageBlock.add(level);
        messageBlock.add(Box.createVerticalStrut(8));
        JLabel message = Theme.label(scoreMessage(result.getScore()), Theme.FONT_HEADING, Theme.TEXT);
        message.setAlignmentX(LEFT_ALIGNMENT);
        messageBlock.add(message);
        messageBlock.add(Box.createVerticalStrut(5));
        JLabel detail = Theme.label(String.format("%.0f%% accuracy  /  10 questions", result.getPercentage()),
                Theme.FONT_BODY, Theme.TEXT_SECONDARY);
        detail.setAlignmentX(LEFT_ALIGNMENT);
        messageBlock.add(detail);

        if (sessionComplete) {
            messageBlock.add(Box.createVerticalStrut(12));
            JLabel complete = Theme.label("All questions completed", Theme.FONT_BODY_BOLD, Theme.TEXT);
            complete.setAlignmentX(LEFT_ALIGNMENT);
            messageBlock.add(complete);
            JLabel completeDetail = Theme.label(
                    "You have used all 200 questions in this session. Start a new session to continue.",
                    Theme.FONT_SMALL, Theme.TEXT_SECONDARY);
            completeDetail.setAlignmentX(LEFT_ALIGNMENT);
            messageBlock.add(completeDetail);
        }
        if (saveError != null) {
            messageBlock.add(Box.createVerticalStrut(10));
            JLabel warning = Theme.label("Score could not be saved: " + oneLine(saveError),
                    Theme.FONT_SMALL, Theme.INCORRECT);
            warning.setAlignmentX(LEFT_ALIGNMENT);
            messageBlock.add(warning);
        }

        card.add(messageBlock, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildReview() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 10));
        wrapper.setOpaque(false);
        wrapper.add(Theme.label("ANSWER REVIEW", Theme.FONT_SMALL, Theme.TEXT_SECONDARY), BorderLayout.NORTH);

        VerticalScrollPanel list = new VerticalScrollPanel(null);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        List<QuestionResult> answers = result.getAnswers();
        for (int i = 0; i < answers.size(); i++) {
            RoundedPanel card = reviewCard(i + 1, answers.get(i));
            card.setAlignmentX(LEFT_ALIGNMENT);
            list.add(card);
            if (i < answers.size() - 1) {
                list.add(Box.createVerticalStrut(10));
            }
        }

        JScrollPane scroll = Theme.scrollPane(list);
        scroll.getViewport().setBackground(Theme.BACKGROUND);
        wrapper.add(scroll, BorderLayout.CENTER);
        return wrapper;
    }

    private RoundedPanel reviewCard(int number, QuestionResult answer) {
        QuizQuestion question = answer.getQuestion();
        boolean correct = answer.isCorrect();

        RoundedPanel card = new RoundedPanel(null, 14, Theme.CARD, correct ? Theme.BORDER : new Color(0x4A3B3B));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));
        header.setAlignmentX(LEFT_ALIGNMENT);
        JLabel meta = Theme.label("QUESTION " + number + "  /  "
                        + question.getSource().getLevel().getDisplayName().toUpperCase()
                        + "  /  " + question.getSource().getTopic().toUpperCase(),
                Theme.FONT_SMALL, Theme.TEXT_MUTED);
        header.add(meta, BorderLayout.WEST);
        JLabel status = Theme.label(correct ? "CORRECT" : "INCORRECT", Theme.FONT_SMALL,
                correct ? Theme.CORRECT : Theme.INCORRECT);
        header.add(status, BorderLayout.EAST);
        card.add(header);
        card.add(Box.createVerticalStrut(8));

        JTextArea prompt = Theme.textBlock(question.getSource().getPrompt(),
                new Font(Font.SANS_SERIF, Font.BOLD, 16), Theme.TEXT, 2);
        prompt.setAlignmentX(LEFT_ALIGNMENT);
        prompt.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        card.add(prompt);
        card.add(Box.createVerticalStrut(8));

        addAnswerLine(card, "Your answer: " + answer.getSelectedOption(),
                correct ? Theme.CORRECT : Theme.INCORRECT);
        addAnswerLine(card, "Correct answer: " + question.getCorrectOption(), Theme.CORRECT);

        card.add(Box.createVerticalStrut(8));
        JTextArea explanation = Theme.textBlock("Why: " + question.getSource().getExplanation(),
                Theme.FONT_BODY, Theme.TEXT_SECONDARY, 2);
        explanation.setAlignmentX(LEFT_ALIGNMENT);
        explanation.setMaximumSize(new Dimension(Integer.MAX_VALUE, 58));
        card.add(explanation);

        return card;
    }

    private void addAnswerLine(JPanel card, String text, Color color) {
        JTextArea line = Theme.textBlock(text, Theme.FONT_BODY, color, 1);
        line.setAlignmentX(LEFT_ALIGNMENT);
        line.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        card.add(line);
        card.add(Box.createVerticalStrut(3));
    }

    private JPanel buildFooter(String saveError) {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        JLabel status = Theme.label(saveError == null ? "Score saved locally." : "Score was not saved.",
                Theme.FONT_SMALL, saveError == null ? Theme.TEXT_MUTED : Theme.INCORRECT);
        footer.add(status, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actions.setOpaque(false);
        RoundedButton home = new RoundedButton("Home", false);
        home.setPreferredSize(new Dimension(108, 46));
        home.addActionListener(e -> listener.onHome());
        actions.add(home);

        if (sessionComplete) {
            RoundedButton newSession = new RoundedButton("Start New Session", true);
            newSession.setPreferredSize(new Dimension(186, 46));
            newSession.addActionListener(e -> listener.onNewSession());
            actions.add(newSession);
        } else {
            RoundedButton next = new RoundedButton("Next Quiz", true);
            next.setPreferredSize(new Dimension(136, 46));
            next.addActionListener(e -> listener.onNextQuiz());
            actions.add(next);
        }
        footer.add(actions, BorderLayout.EAST);
        return footer;
    }

    private String scoreMessage(int score) {
        if (score == 10) {
            return "Perfect run.";
        }
        if (score >= 8) {
            return "Excellent work.";
        }
        if (score >= 6) {
            return "Solid result.";
        }
        if (score >= 4) {
            return "Keep practising.";
        }
        return "Review the explanations and try again.";
    }

    private static String oneLine(String text) {
        return text == null ? "" : text.replace('\n', ' ');
    }
}
