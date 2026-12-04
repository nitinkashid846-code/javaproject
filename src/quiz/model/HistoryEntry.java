package quiz.model;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Objects;

/** One completed quiz in the in-memory session history. */
public final class HistoryEntry {
    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm").withZone(ZoneId.systemDefault());

    private final int number;
    private final Instant timestamp;
    private final Level level;
    private final int score;
    private final int total;

    public HistoryEntry(int number, Instant timestamp, Level level, int score, int total) {
        if (number < 1) {
            throw new IllegalArgumentException("History number must be positive");
        }
        if (total <= 0) {
            throw new IllegalArgumentException("Total must be positive");
        }
        if (score < 0 || score > total) {
            throw new IllegalArgumentException("Score must be between 0 and total");
        }
        this.number = number;
        this.timestamp = Objects.requireNonNull(timestamp, "timestamp");
        this.level = Objects.requireNonNull(level, "level");
        this.score = score;
        this.total = total;
    }

    public int getNumber() {
        return number;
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

    public double getPercentage() {
        return (score * 100.0) / total;
    }
}
