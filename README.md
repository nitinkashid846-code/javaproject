# Offline Java Quiz Platform

A pure Java desktop quiz application built with Swing. It works fully offline, loads exactly 200 Java questions from a local text file, and stores high scores on the same machine.

No external libraries, build tools, database, HTML, CSS, or network access are used.

## Requirements

- JDK 17 or newer
- Windows, macOS, or Linux with a graphical desktop

## Folder structure

```text
javaproject/
|-- build.bat
|-- run.bat
|-- README.md
|-- data/
|   |-- questions.txt          Complete 200-question bank
|   `-- scores.txt             Created automatically after the first quiz
|-- src/
|   `-- quiz/
|       |-- Main.java          Application entry point and data paths
|       |-- model/
|       |   |-- Level.java
|       |   |-- Question.java
|       |   |-- QuizQuestion.java
|       |   |-- QuestionResult.java
|       |   |-- QuizResult.java
|       |   |-- ScoreRecord.java
|       |   `-- HistoryEntry.java
|       |-- data/
|       |   |-- DataException.java
|       |   |-- QuestionRepository.java
|       |   `-- ScoreRepository.java
|       |-- service/
|       |   |-- QuizService.java
|       |   `-- HistoryService.java
|       `-- ui/
|           |-- Theme.java
|           |-- RoundedPanel.java
|           |-- RoundedButton.java
|           |-- RoundedProgressBar.java
|           |-- OptionCard.java
|           |-- VerticalScrollPanel.java
|           |-- HomePanel.java
|           |-- QuizPanel.java
|           |-- ResultPanel.java
|           |-- HighScoresDialog.java
|           |-- HistoryDialog.java
|           `-- QuizFrame.java
`-- out/                       Created by the build command
```

## Compile and run on Windows

The simplest option:

```bat
build.bat
run.bat
```

Manual commands from the project root:

```bat
if exist out rmdir /s /q out
mkdir out
javac -encoding UTF-8 -d out -sourcepath src src\quiz\Main.java
java -cp out quiz.Main
```

## Compile and run from PowerShell

```powershell
New-Item -ItemType Directory -Force -Path out | Out-Null
$sources = Get-ChildItem -Path src -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -encoding UTF-8 -d out $sources
java -cp out quiz.Main
```

## Compile and run on macOS or Linux

```bash
rm -rf out
mkdir -p out
javac -encoding UTF-8 -d out -sourcepath src src/quiz/Main.java
java -cp out quiz.Main
```

Run the commands from the project root so the application can find `data/questions.txt`.

## How the session works

- Each quiz contains 10 questions.
- Question order is shuffled for every quiz.
- The four answer options are shuffled independently for every question.
- A question is marked as used when its quiz starts.
- The no-repeat rule covers every level, so no question appears twice in the same session.
- Mixed mode draws from all levels. Level modes only draw from their level.
- A level-specific quiz is not started when fewer than 10 unused questions remain in that level; the app explains this and lets you choose Mixed or another level.
- After all 200 questions are used, the app shows **All questions completed** and offers a new session.
- The **History** button shows every completed quiz from the current app session.
- The **Reset Session** button makes all 200 questions available again and clears the in-memory history. Saved high scores are not affected.

## Session history

History exists only in local memory:

- It is added after each completed quiz.
- It contains the quiz number, date and time, level, score, and total.
- It is cleared by **Reset Session**, by starting a new session after all 200 questions, or by closing the application.
- It is never written to a file.

Persisted high scores remain separate in `data/scores.txt`.

## Local data formats

`data/questions.txt` is UTF-8, one question per line:

```text
id|LEVEL|Topic|Question|Option 1|Option 2|Option 3|Option 4|Correct number (1-4)|Explanation
```

The loader validates:

- exactly 200 questions
- IDs 1 through 200 with no duplicates
- 70 BASIC, 70 INTERMEDIATE, and 60 ADVANCED questions
- four non-blank options per question
- a correct answer number from 1 to 4
- unique question text

If the file is missing or invalid, the app shows a readable error with the file location and line number instead of crashing.

`data/scores.txt` is created automatically. Each score is stored as:

```text
instant|LEVEL|score|total
```

Damaged score lines are skipped, and the high-score dialog reports how many were ignored.
