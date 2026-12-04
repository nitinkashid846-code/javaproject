package quiz;

import quiz.data.DataException;
import quiz.data.QuestionRepository;
import quiz.data.ScoreRepository;
import quiz.service.HistoryService;
import quiz.service.QuizService;
import quiz.ui.QuizFrame;
import quiz.ui.Theme;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.util.Random;

/** Entry point for the Offline Java Quiz Platform. */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::start);
    }

    private static void start() {
        Theme.install();

        Path questionFile = Path.of("data", "questions.txt");
        Path scoreFile = Path.of("data", "scores.txt");

        try {
            QuestionRepository questionRepository = new QuestionRepository(questionFile);
            QuizService service = new QuizService(questionRepository.load(), new Random());
            ScoreRepository scoreRepository = new ScoreRepository(scoreFile);
            HistoryService historyService = new HistoryService();

            QuizFrame frame = new QuizFrame(service, scoreRepository, historyService);
            frame.setVisible(true);
        } catch (DataException e) {
            showStartupError(e);
        } catch (RuntimeException e) {
            showStartupError(new DataException(
                    "The application could not start because of an unexpected error.\n" + e.getMessage(), e));
        }
    }

    private static void showStartupError(Exception error) {
        String message = error.getMessage();
        if (message == null || message.isBlank()) {
            message = error.getClass().getSimpleName();
        }
        System.err.println(message);
        JOptionPane.showMessageDialog(null,
                message + "\n\nQuestion file: " + Path.of("data", "questions.txt").toAbsolutePath(),
                "Offline Java Quiz Platform",
                JOptionPane.ERROR_MESSAGE);
    }
}
