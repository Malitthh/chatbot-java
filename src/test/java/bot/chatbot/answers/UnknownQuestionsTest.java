package bot.chatbot.answers;

import static org.assertj.core.api.Assertions.assertThat;

import bot.chatbot.Risk;
import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@Tag(Risk.LEARNING)
class UnknownQuestionsTest {

    @TempDir
    private Path folder;

    private Path file;

    @BeforeEach
    void chooseFile() {
        file = folder.resolve("unknown.txt");
    }

    @Test
    @DisplayName("A new question goes to the end, and the older ones stay, also after a restart")
    void addsToTheEnd() throws IOException {
        new UnknownQuestions(file).save(Question.of("Is there a night train?"));

        new UnknownQuestions(file).save(Question.of("Can I rent a tuk-tuk?"));

        assertThat(file).hasContent("is there a night train\ncan i rent a tuk-tuk");
    }

    @Test
    @DisplayName("The same question is written down once")
    void savesOnce() throws IOException {
        var unknown = new UnknownQuestions(file);
        unknown.save(Question.of("Is there a night train?"));

        unknown.save(Question.of("is there a NIGHT train"));

        assertThat(file).hasContent("is there a night train");
    }
}
