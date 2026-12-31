package bot.chatbot.answers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/** A file with the questions that the bot couldn't answer. The owner of the bot reads it and adds the answers. */
public final class UnknownQuestions {

    private final Path file;

    public UnknownQuestions(Path file) {
        this.file = file;
    }

    /** Adds the question at the end, unless it is there already. */
    public void save(Question question) throws IOException {
        if (Files.exists(file) && Files.readAllLines(file).contains(question.text())) {
            return;
        }
        Files.write(file, List.of(question.text()), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
