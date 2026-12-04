package quiz.model;

import java.util.Objects;

/** One answer in a completed quiz. */
public final class QuestionResult {
    private final QuizQuestion question;
    private final int selectedOptionIndex;

    public QuestionResult(QuizQuestion question, int selectedOptionIndex) {
        this.question = Objects.requireNonNull(question, "question");
        this.selectedOptionIndex = selectedOptionIndex;
    }

    public QuizQuestion getQuestion() {
        return question;
    }

    public int getSelectedOptionIndex() {
        return selectedOptionIndex;
    }

    public boolean isCorrect() {
        return question.isCorrect(selectedOptionIndex);
    }

    public String getSelectedOption() {
        if (selectedOptionIndex < 0 || selectedOptionIndex >= question.getOptions().size()) {
            return "No answer";
        }
        return question.getOptions().get(selectedOptionIndex);
    }
}
