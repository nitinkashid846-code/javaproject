package quiz.model;

/**
 * Quiz selection levels. MIXED is only used as a selection and never as the
 * level stored on an individual question.
 */
public enum Level {
    MIXED("Mixed"),
    BASIC("Basic"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced");

    private final String displayName;

    Level(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    /** True when a question at {@code questionLevel} belongs to this selection. */
    public boolean includes(Level questionLevel) {
        return this == MIXED || this == questionLevel;
    }

    /** Parses a level from the question file and rejects the selection-only MIXED value. */
    public static Level parseQuestionLevel(String raw) {
        Level level = parse(raw);
        if (level == MIXED) {
            throw new IllegalArgumentException("MIXED is not a question level");
        }
        return level;
    }

    /** Case-insensitive parser used by the file repository. */
    public static Level parse(String raw) {
        if (raw == null) {
            throw new IllegalArgumentException("Level is missing");
        }
        return switch (raw.trim().toUpperCase()) {
            case "MIXED" -> MIXED;
            case "BASIC" -> BASIC;
            case "INTERMEDIATE" -> INTERMEDIATE;
            case "ADVANCED" -> ADVANCED;
            default -> throw new IllegalArgumentException("Unknown level: " + raw);
        };
    }
}
