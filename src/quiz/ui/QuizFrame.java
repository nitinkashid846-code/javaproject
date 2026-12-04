package quiz.ui;

import quiz.data.DataException;
import quiz.data.ScoreRepository;
import quiz.model.Level;
import quiz.model.QuizQuestion;
import quiz.model.QuizResult;
import quiz.model.ScoreRecord;
import quiz.service.HistoryService;
import quiz.service.QuizService;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.time.Instant;
import java.util.List;

/** Application frame and screen controller. */
public final class QuizFrame extends JFrame {
    private static final String HOME = "home";
    private static final String QUIZ = "quiz";
    private static final String RESULT = "result";

    private final QuizService quizService;
    private final ScoreRepository scoreRepository;
    private final HistoryService historyService;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel screenHost = new JPanel(cardLayout);
    private final HomePanel homePanel;

    private QuizPanel quizPanel;
    private ResultPanel resultPanel;
    private Level lastSelection = Level.MIXED;

    public QuizFrame(
            QuizService quizService,
            ScoreRepository scoreRepository,
            HistoryService historyService) {
        super("Offline Java Quiz Platform");
        this.quizService = quizService;
        this.scoreRepository = scoreRepository;
        this.historyService = historyService;

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 720));
        setSize(1120, 780);
        setLocationRelativeTo(null);
        setBackground(Theme.BACKGROUND);

        screenHost.setBackground(Theme.BACKGROUND);
        getContentPane().setBackground(Theme.BACKGROUND);
        getContentPane().add(screenHost);

        homePanel = new HomePanel(new HomePanel.Listener() {
            @Override
            public void onStartQuiz(Level level) {
                if (quizService.isSessionComplete()) {
                    offerNewSession();
                    showHome();
                } else {
                    beginQuiz(level);
                }
            }

            @Override
            public void onHighScores() {
                new HighScoresDialog(QuizFrame.this, QuizFrame.this.scoreRepository).setVisible(true);
            }

            @Override
            public void onHistory() {
                new HistoryDialog(QuizFrame.this, QuizFrame.this.historyService).setVisible(true);
            }

            @Override
            public void onResetSession() {
                resetSession();
            }
        });
        screenHost.add(homePanel, HOME);
        showHome();
    }

    private void showHome() {
        homePanel.refresh(quizService, historyService);
        cardLayout.show(screenHost, HOME);
    }

    /**
     * Starts a quiz. If the selected level has fewer than 10 unused questions, the user is
     * told and returned to Home rather than breaking the 10-question rule.
     */
    private boolean beginQuiz(Level level) {
        try {
            List<QuizQuestion> quiz = quizService.createQuiz(level);
            lastSelection = level;

            if (quizPanel != null) {
                screenHost.remove(quizPanel);
            }
            quizPanel = new QuizPanel(quiz, level, answers -> finishQuiz(level, quiz, answers));
            screenHost.add(quizPanel, QUIZ);
            cardLayout.show(screenHost, QUIZ);
            return true;
        } catch (QuizService.QuizUnavailableException e) {
            if (e.isSessionComplete()) {
                offerNewSession();
                showHome();
            } else {
                JOptionPane.showMessageDialog(this, e.getMessage(),
                        "Not enough questions", JOptionPane.INFORMATION_MESSAGE);
                showHome();
            }
            return false;
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(this,
                    "The quiz could not be created:\n" + e.getMessage(),
                    "Quiz error", JOptionPane.ERROR_MESSAGE);
            showHome();
            return false;
        }
    }

    private void finishQuiz(Level level, List<QuizQuestion> quiz, List<Integer> answers) {
        QuizResult result = quizService.grade(level, quiz, answers);
        historyService.add(level, result.getScore(), result.getTotal());
        String saveError = null;
        try {
            scoreRepository.save(new ScoreRecord(Instant.now(), level, result.getScore(), result.getTotal()));
        } catch (DataException e) {
            saveError = e.getMessage();
        }

        boolean sessionComplete = quizService.isSessionComplete();
        if (resultPanel != null) {
            screenHost.remove(resultPanel);
        }
        resultPanel = new ResultPanel(result, sessionComplete, saveError, new ResultPanel.Listener() {
            @Override
            public void onNextQuiz() {
                beginQuiz(lastSelection);
            }

            @Override
            public void onHome() {
                showHome();
            }

            @Override
            public void onNewSession() {
                if (offerNewSession()) {
                    showHome();
                }
            }
        });
        screenHost.add(resultPanel, RESULT);
        cardLayout.show(screenHost, RESULT);
    }

    /** Offers a clean session once all 200 questions have been used. */
    private boolean offerNewSession() {
        if (!quizService.isSessionComplete()) {
            return false;
        }
        int choice = JOptionPane.showConfirmDialog(this,
                "All questions completed.\n\nStart a new session and make all 200 questions available again?\n"
                        + "The in-memory quiz history will be cleared. Saved high scores are kept.",
                "All questions completed",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            clearSessionData();
            return true;
        }
        return false;
    }

    /** Resets the no-repeat tracker and clears session history after confirmation. */
    private void resetSession() {
        if (quizService.usedTotal() == 0 && historyService.size() == 0) {
            JOptionPane.showMessageDialog(this,
                    "There is nothing to reset yet.",
                    "Reset session", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
                "Reset this session?\n\n"
                        + "All 200 questions will become available again and the in-memory quiz history "
                        + "will be cleared.\nSaved high scores are not affected.",
                "Reset session",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.PLAIN_MESSAGE);
        if (choice == JOptionPane.YES_OPTION) {
            clearSessionData();
            showHome();
        }
    }

    private void clearSessionData() {
        quizService.startNewSession();
        historyService.clear();
    }
}
