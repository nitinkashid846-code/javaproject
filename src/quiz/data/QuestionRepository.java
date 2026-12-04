package quiz.data;

import quiz.model.Level;
import quiz.model.Question;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Loads the pipe-delimited question bank.
 *
 * <p>Format (one line per question, 10 fields):
 * id|LEVEL|Topic|Question|Option 1|Option 2|Option 3|Option 4|Correct number (1-4)|Explanation
 */
public final class QuestionRepository {
    public static final int EXPECTED_TOTAL = 200;
    public static final int EXPECTED_BASIC = 70;
    public static final int EXPECTED_INTERMEDIATE = 70;
    public static final int EXPECTED_ADVANCED = 60;

    private final Path file;

    public QuestionRepository(Path file) {
        this.file = file;
    }

    public Path getFile() {
        return file;
    }

    /**
     * Parses and validates the complete question bank.
     *
     * @throws DataException if the file is missing, unreadable, malformed, or does not contain
     *                       exactly the required number of unique questions
     */
    public List<Question> load() throws DataException {
        if (!Files.exists(file)) {
            throw new DataException("Question bank not found:\n" + file.toAbsolutePath()
                    + "\n\nExpected the data/questions.txt file next to the project.");
        }
        if (!Files.isRegularFile(file)) {
            throw new DataException("Question bank path is not a regular file:\n" + file.toAbsolutePath());
        }

        List<String> lines;
        try {
            lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataException("Could not read question bank:\n" + file.toAbsolutePath(), e);
        }

        List<Question> questions = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        Set<String> prompts = new HashSet<>();
        Map<Level, Integer> levelCounts = new EnumMap<>(Level.class);

        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i).strip();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            int lineNumber = i + 1;
            Question question = parseLine(line, lineNumber);
            if (!ids.add(question.getId())) {
                throw new DataException("Duplicate question id " + question.getId()
                        + " at line " + lineNumber + ".");
            }
            String normalisedPrompt = question.getPrompt()
                    .replaceAll("\\s+", " ")
                    .toLowerCase(Locale.ROOT);
            if (!prompts.add(normalisedPrompt)) {
                throw new DataException("Duplicate question text at line " + lineNumber + ".");
            }
            questions.add(question);
            levelCounts.merge(question.getLevel(), 1, Integer::sum);
        }

        validateTotals(questions, ids, levelCounts);
        return List.copyOf(questions);
    }

    private Question parseLine(String line, int lineNumber) throws DataException {
        String[] parts = line.split("\\|", -1);
        if (parts.length != 10) {
            throw new DataException("Line " + lineNumber + " must have 10 pipe-delimited fields, found "
                    + parts.length + ".");
        }

        for (int i = 0; i < parts.length; i++) {
            parts[i] = parts[i].strip();
        }

        try {
            int id = Integer.parseInt(parts[0]);
            Level level = Level.parseQuestionLevel(parts[1]);
            int correctNumber = Integer.parseInt(parts[8]);
            if (correctNumber < 1 || correctNumber > 4) {
                throw new IllegalArgumentException("Correct answer must be 1, 2, 3 or 4");
            }
            List<String> options = List.of(parts[4], parts[5], parts[6], parts[7]);
            return new Question(id, level, parts[2], parts[3], options, correctNumber - 1, parts[9]);
        } catch (IllegalArgumentException e) {
            throw new DataException("Invalid question at line " + lineNumber + ": " + e.getMessage(), e);
        }
    }

    private void validateTotals(List<Question> questions, Set<Integer> ids, Map<Level, Integer> counts)
            throws DataException {

        if (questions.size() != EXPECTED_TOTAL) {
            throw new DataException("Question bank must contain exactly " + EXPECTED_TOTAL
                    + " questions, found " + questions.size() + ".");
        }
        for (int id = 1; id <= EXPECTED_TOTAL; id++) {
            if (!ids.contains(id)) {
                throw new DataException("Question bank is missing id " + id + ".");
            }
        }

        int basic = counts.getOrDefault(Level.BASIC, 0);
        int intermediate = counts.getOrDefault(Level.INTERMEDIATE, 0);
        int advanced = counts.getOrDefault(Level.ADVANCED, 0);
        if (basic != EXPECTED_BASIC || intermediate != EXPECTED_INTERMEDIATE
                || advanced != EXPECTED_ADVANCED) {
            throw new DataException("Expected 70 basic, 70 intermediate and 60 advanced questions; found "
                    + basic + ", " + intermediate + ", " + advanced + ".");
        }
    }
}
