package quiz.data;

import quiz.model.Level;
import quiz.model.ScoreRecord;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Stores high scores in a small local text file. */
public final class ScoreRepository {
    private final Path file;

    public ScoreRepository(Path file) {
        this.file = file;
    }

    public Path getFile() {
        return file;
    }

    /** Appends one score and creates the data directory and file when necessary. */
    public synchronized void save(ScoreRecord record) throws DataException {
        try {
            Path parent = file.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(file, record.toStorageLine() + System.lineSeparator(),
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new DataException("Could not save the score to:\n" + file.toAbsolutePath(), e);
        }
    }

    /**
     * Loads every valid score. Malformed lines are skipped and counted so the UI can warn
     * instead of crashing because of one damaged entry.
     */
    public synchronized LoadResult load() throws DataException {
        if (!Files.exists(file)) {
            return new LoadResult(List.of(), 0);
        }
        if (!Files.isRegularFile(file)) {
            throw new DataException("Scores path is not a regular file:\n" + file.toAbsolutePath());
        }

        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataException("Could not read the score file:\n" + file.toAbsolutePath(), e);
        }

        List<ScoreRecord> scores = new ArrayList<>();
        int skipped = 0;
        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }
            try {
                String[] parts = line.strip().split("\\|", -1);
                if (parts.length != 4) {
                    throw new IllegalArgumentException("Expected 4 fields");
                }
                ScoreRecord record = new ScoreRecord(
                        Instant.parse(parts[0]),
                        Level.parse(parts[1]),
                        Integer.parseInt(parts[2]),
                        Integer.parseInt(parts[3]));
                scores.add(record);
            } catch (RuntimeException e) {
                skipped++;
            }
        }
        return new LoadResult(List.copyOf(scores), skipped);
    }

    public List<ScoreRecord> topScores(int limit) throws DataException {
        return load().scores().stream()
                .sorted(Comparator.comparingInt(ScoreRecord::getScore).reversed()
                        .thenComparing(ScoreRecord::getTimestamp, Comparator.reverseOrder()))
                .limit(Math.max(0, limit))
                .toList();
    }

    /** Scores plus the number of skipped damaged lines. */
    public record LoadResult(List<ScoreRecord> scores, int skippedLines) {
    }
}
