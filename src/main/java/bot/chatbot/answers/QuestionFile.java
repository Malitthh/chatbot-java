package bot.chatbot.answers;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Reads questions.txt. A mistake in the file stops the bot at the start, with the number of the line. */
public final class QuestionFile {

    private static final String FILE = "/questions.txt";

    private QuestionFile() {}

    public static List<Topic> load() {
        try (InputStream file = QuestionFile.class.getResourceAsStream(FILE)) {
            return parse(new String(file.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + FILE, e);
        }
    }

    static List<Topic> parse(String content) {
        List<Topic> topics = new ArrayList<>();
        Set<Question> known = new HashSet<>();
        int number = 0;
        for (String line : content.lines().toList()) {
            number++;
            if (line.isBlank() || line.startsWith("#")) {
                continue;
            }
            Topic topic = parseLine(line, number);
            for (String question : topic.questions()) {
                check(known.add(Question.of(question)), number, "the question '" + question + "' is there twice");
            }
            topics.add(topic);
        }
        return List.copyOf(topics);
    }

    private static Topic parseLine(String line, int number) {
        String[] parts = line.split("\\|", -1);
        check(parts.length == 2, number, "expected 'question | answer'");
        List<String> questions = split(parts[0]);
        List<String> answers = split(parts[1]);
        check(!questions.contains("") && !answers.contains(""), number, "a question or an answer is empty");
        return new Topic(questions, answers);
    }

    private static List<String> split(String part) {
        return Arrays.stream(part.split(";", -1)).map(String::strip).toList();
    }

    private static void check(boolean correct, int number, String problem) {
        if (!correct) {
            throw new IllegalArgumentException("questions.txt, line " + number + ": " + problem);
        }
    }
}
