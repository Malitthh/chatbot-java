package bot.chatbot.answers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;

import bot.chatbot.Risk;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag(Risk.CONTENT)
class QuestionFileTest {

    @Test
    @DisplayName("Questions and answers are separated, and comments and empty lines don't count")
    void readsTopics() {
        var topics = QuestionFile.parse("# greetings\n\nhi ; hello | Hi! ; Hello!\nbye | See you.\n");

        assertThat(topics)
                .containsExactly(
                        new Topic(List.of("hi", "hello"), List.of("Hi!", "Hello!")),
                        new Topic(List.of("bye"), List.of("See you.")));
    }

    @ParameterizedTest
    @DisplayName("A mistake is reported with the number of the line")
    @CsvSource(delimiter = '!', textBlock = """
                    no answer here          ! expected 'question | answer'
                    one | two | three       ! expected 'question | answer'
                    hi ; | Hello            ! a question or an answer is empty
                    hi |                    ! a question or an answer is empty
                    Good morning? | Hello   ! the question 'Good morning?' is there twice
                    """)
    void reportsTheLine(String badLine, String problem) {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> QuestionFile.parse("good morning | Good morning!\n" + badLine))
                .withMessage("questions.txt, line 2: " + problem);
    }

    @Test
    @DisplayName("The bot finds an answer to every question in the real file")
    void realFileIsComplete() {
        var topics = QuestionFile.load();
        var book = new AnswerBook(topics, new Random());

        assertThat(topics)
                .isNotEmpty()
                .allSatisfy(topic -> assertThat(topic.questions())
                        .allSatisfy(question -> assertThat(book.answerTo(Question.of(question)))
                                .hasValueSatisfying(
                                        answer -> assertThat(topic.answers()).contains(answer))));
    }
}
