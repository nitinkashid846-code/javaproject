package quiz.model;

import java.util.List;
import java.util.Objects;

/** A session question with its answer options already shuffled. */
public final class QuizQuestion {
    private final Question source;
    private final List<String> options;
    private final int correctOptionIndex;

    public QuizQuestion(Question source, List<String> shuffledOptions, int correctOptionIndex) {
        this.source = Objects.requireNonNull(source, "source");
        this.options = List.copyOf(Objects.requireNonNull(shuffledOptions, "shuffledOptions"));
        if (this.options.size() != 4) {
            throw new IllegalArgumentException("A quiz question needs exactly 4 options");
        }
        if (correctOptionIndex < 0 || correctOptionIndex >= this.options.size()) {
            throw new IllegalArgumentException("Invalid shuffled correct option index");
        }
        this.correctOptionIndex = correctOptionIndex;
    }

    public Question getSource() {
        return source;
    }

    public List<String> getOptions() {
        return options;
    }

    public int getCorrectOptionIndex() {
        return correctOptionIndex;
    }

    public String getCorrectOption() {
        return options.get(correctOptionIndex);
    }

    public boolean isCorrect(int selectedOptionIndex) {
        return selectedOptionIndex == correctOptionIndex;
    }
}
