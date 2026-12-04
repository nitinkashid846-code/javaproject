package quiz.service;

import quiz.model.Level;
import quiz.model.Question;
import quiz.model.QuestionResult;
import quiz.model.QuizQuestion;
import quiz.model.QuizResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Set;

/**
 * Owns the in-memory session. Questions are reserved when a quiz is created, so the
 * no-repeat rule covers every level and every quiz until the app closes.
 */
public final class QuizService {
    public static final int QUESTIONS_PER_QUIZ = 10;

    private final List<Question> allQuestions;
    private final Set<Integer> usedQuestionIds = new HashSet<>();
    private final Random random;

    public QuizService(List<Question> questions, Random random) {
        Objects.requireNonNull(questions, "questions");
        if (questions.size() < QUESTIONS_PER_QUIZ) {
            throw new IllegalArgumentException("The question bank needs at least 10 questions");
        }
        Set<Integer> uniqueIds = new HashSet<>();
        for (Question question : questions) {
            if (!uniqueIds.add(question.getId())) {
                throw new IllegalArgumentException("Duplicate question id: " + question.getId());
            }
        }
        this.allQuestions = List.copyOf(questions);
        this.random = Objects.requireNonNull(random, "random");
    }

    /**
     * Creates a shuffled 10-question quiz and immediately marks those questions as used.
     *
     * @throws QuizUnavailableException when the session is complete or the selected level has
     *                                  fewer than 10 unused questions
     */
    public List<QuizQuestion> createQuiz(Level level) throws QuizUnavailableException {
        Objects.requireNonNull(level, "level");
        int totalRemaining = remainingTotal();
        if (totalRemaining == 0) {
            throw new QuizUnavailableException(level, 0, true,
                    "All questions completed.");
        }

        int levelRemaining = remaining(level);
        if (levelRemaining < QUESTIONS_PER_QUIZ) {
            throw new QuizUnavailableException(level, levelRemaining, false,
                    "Only " + levelRemaining + " unused " + level.getDisplayName()
                            + " question(s) remain. A quiz needs 10. Choose Mixed or another level.");
        }

        List<Question> candidates = new ArrayList<>();
        for (Question question : allQuestions) {
            if (!usedQuestionIds.contains(question.getId()) && level.includes(question.getLevel())) {
                candidates.add(question);
            }
        }
        Collections.shuffle(candidates, random);

        List<Question> selected = new ArrayList<>(candidates.subList(0, QUESTIONS_PER_QUIZ));
        for (Question question : selected) {
            usedQuestionIds.add(question.getId());
        }
        Collections.shuffle(selected, random);

        List<QuizQuestion> quiz = new ArrayList<>(QUESTIONS_PER_QUIZ);
        for (Question question : selected) {
            quiz.add(shuffleOptions(question));
        }
        return List.copyOf(quiz);
    }

    private QuizQuestion shuffleOptions(Question question) {
        List<Integer> order = new ArrayList<>(List.of(0, 1, 2, 3));
        Collections.shuffle(order, random);

        List<String> shuffled = new ArrayList<>(4);
        int shuffledCorrectIndex = -1;
        for (int i = 0; i < order.size(); i++) {
            int originalIndex = order.get(i);
            shuffled.add(question.getOptions().get(originalIndex));
            if (originalIndex == question.getCorrectOptionIndex()) {
                shuffledCorrectIndex = i;
            }
        }
        if (shuffledCorrectIndex < 0) {
            throw new IllegalStateException("Could not locate the correct option for question "
                    + question.getId());
        }
        return new QuizQuestion(question, shuffled, shuffledCorrectIndex);
    }

    /** Grades a finished quiz against the shuffled option positions. */
    public QuizResult grade(Level selectionLevel, List<QuizQuestion> quiz, List<Integer> selectedOptions) {
        Objects.requireNonNull(selectionLevel, "selectionLevel");
        Objects.requireNonNull(quiz, "quiz");
        Objects.requireNonNull(selectedOptions, "selectedOptions");
        if (quiz.size() != selectedOptions.size()) {
            throw new IllegalArgumentException("Quiz and answer counts do not match");
        }
        if (quiz.isEmpty()) {
            throw new IllegalArgumentException("Cannot grade an empty quiz");
        }

        List<QuestionResult> answers = new ArrayList<>(quiz.size());
        for (int i = 0; i < quiz.size(); i++) {
            int selected = selectedOptions.get(i);
            if (selected < -1 || selected >= 4) {
                throw new IllegalArgumentException("Invalid selected option index: " + selected);
            }
            answers.add(new QuestionResult(quiz.get(i), selected));
        }
        return new QuizResult(selectionLevel, answers);
    }

    public int remaining(Level level) {
        int count = 0;
        for (Question question : allQuestions) {
            if (!usedQuestionIds.contains(question.getId()) && level.includes(question.getLevel())) {
                count++;
            }
        }
        return count;
    }

    public int remainingTotal() {
        return allQuestions.size() - usedQuestionIds.size();
    }

    public int usedTotal() {
        return usedQuestionIds.size();
    }

    public int totalQuestions() {
        return allQuestions.size();
    }

    public boolean isSessionComplete() {
        return usedQuestionIds.size() >= allQuestions.size();
    }

    /** Begins a fresh no-repeat cycle. Intended only after all 200 questions are completed. */
    public void startNewSession() {
        usedQuestionIds.clear();
    }

    public static final class QuizUnavailableException extends Exception {
        private final Level level;
        private final int remainingForLevel;
        private final boolean sessionComplete;

        public QuizUnavailableException(
                Level level, int remainingForLevel, boolean sessionComplete, String message) {
            super(message);
            this.level = level;
            this.remainingForLevel = remainingForLevel;
            this.sessionComplete = sessionComplete;
        }

        public Level getLevel() {
            return level;
        }

        public int getRemainingForLevel() {
            return remainingForLevel;
        }

        public boolean isSessionComplete() {
            return sessionComplete;
        }
    }
}
