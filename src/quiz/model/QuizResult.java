package quiz.model;

import java.util.List;
import java.util.Objects;

/** Immutable result of one 10-question quiz. */
public final class QuizResult {
    private final Level level;
    private final List<QuestionResult> answers;

    public QuizResult(Level level, List<QuestionResult> answers) {
        this.level = Objects.requireNonNull(level, "level");
        this.answers = List.copyOf(Objects.requireNonNull(answers, "answers"));
    }

    public Level getLevel() {
        return level;
    }

    public List<QuestionResult> getAnswers() {
        return answers;
    }

    public int getScore() {
        return (int) answers.stream().filter(QuestionResult::isCorrect).count();
    }

    public int getTotal() {
        return answers.size();
    }

    public double getPercentage() {
        return getTotal() == 0 ? 0.0 : (getScore() * 100.0) / getTotal();
    }
}
