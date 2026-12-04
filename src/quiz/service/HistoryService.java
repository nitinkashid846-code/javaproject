package quiz.service;

import quiz.model.HistoryEntry;
import quiz.model.Level;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Session history kept only in local memory. It is cleared when the user resets the
 * session or closes the application, and is never written to disk.
 */
public final class HistoryService {
    private final List<HistoryEntry> entries = new ArrayList<>();
    private int nextNumber = 1;

    /** Records a completed quiz and returns the new history entry. */
    public synchronized HistoryEntry add(Level level, int score, int total) {
        HistoryEntry entry = new HistoryEntry(nextNumber++, Instant.now(), level, score, total);
        entries.add(entry);
        return entry;
    }

    /** Returns newest entries first, up to the requested limit. */
    public synchronized List<HistoryEntry> newestFirst(int limit) {
        return entries.stream()
                .sorted(Comparator.comparingInt(HistoryEntry::getNumber).reversed())
                .limit(Math.max(0, limit))
                .toList();
    }

    public synchronized List<HistoryEntry> entries() {
        return List.copyOf(entries);
    }

    public synchronized int size() {
        return entries.size();
    }

    public synchronized int bestScore() {
        return entries.stream().mapToInt(HistoryEntry::getScore).max().orElse(0);
    }

    public synchronized double averagePercentage() {
        if (entries.isEmpty()) {
            return 0.0;
        }
        return entries.stream().mapToDouble(HistoryEntry::getPercentage).average().orElse(0.0);
    }

    /** Clears the in-memory history and restarts numbering at 1. */
    public synchronized void clear() {
        entries.clear();
        nextNumber = 1;
    }
}
