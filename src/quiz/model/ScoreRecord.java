package quiz.model;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/** A locally persisted quiz score. */
public final class ScoreRecord {
    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm").withZone(ZoneId.systemDefault());

    private final Instant timestamp;
    private final Level level;
    private final int score;
    private final int total;

    public ScoreRecord(Instant timestamp, Level level, int score, int total) {
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
        this.level = Objects.requireNonNull(level, "level");
        if (total <= 0) {
            throw new IllegalArgumentException("Total must be positive");
        }
        if (score < 0 || score > total) {
            throw new IllegalArgumentException("Score must be between 0 and total");
        }
        this.score = score;
        this.total = total;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public Level getLevel() {
        return level;
    }

    public int getScore() {
        return score;
    }

    public int getTotal() {
        return total;
    }

    public String getDisplayTimestamp() {
        return DISPLAY_FORMAT.format(timestamp);
    }

    /** Pipe-delimited line written to data/scores.txt. */
    public String toStorageLine() {
        return timestamp + "|" + level.name() + "|" + score + "|" + total;
    }
}
