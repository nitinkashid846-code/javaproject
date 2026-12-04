package quiz.model;

import java.util.List;
import java.util.Objects;

/** Immutable question loaded from the local text bank. */
public final class Question {
    private final int id;
    private final Level level;
    private final String topic;
    private final String prompt;
    private final List<String> options;
    private final int correctOptionIndex;
    private final String explanation;

    public Question(
            int id,
            Level level,
            String topic,
            String prompt,
            List<String> options,
            int correctOptionIndex,
            String explanation) {

        if (id < 1) {
            throw new IllegalArgumentException("Question id must be positive");
        }
        if (level == null || level == Level.MIXED) {
            throw new IllegalArgumentException("Question level must be BASIC, INTERMEDIATE or ADVANCED");
        }
        this.id = id;
        this.level = level;
        this.topic = requireText(topic, "topic");
        this.prompt = requireText(prompt, "prompt");
        this.options = List.copyOf(Objects.requireNonNull(options, "options"));
        if (this.options.size() != 4) {
            throw new IllegalArgumentException("Question " + id + " must have exactly 4 options");
        }
        for (int i = 0; i < this.options.size(); i++) {
            if (this.options.get(i) == null || this.options.get(i).isBlank()) {
                throw new IllegalArgumentException("Question " + id + " has a blank option");
            }
        }
        if (correctOptionIndex < 0 || correctOptionIndex >= this.options.size()) {
            throw new IllegalArgumentException("Question " + id + " has an invalid correct option index");
        }
        this.correctOptionIndex = correctOptionIndex;
        this.explanation = requireText(explanation, "explanation");
    }

    private static String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Question " + field + " must not be blank");
        }
        return value.trim();
    }

    public int getId() {
        return id;
    }

    public Level getLevel() {
        return level;
    }

    public String getTopic() {
        return topic;
    }

    public String getPrompt() {
        return prompt;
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

    public String getExplanation() {
        return explanation;
    }
}
