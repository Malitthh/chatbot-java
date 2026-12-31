package bot.chatbot.answers;

import static org.assertj.core.api.Assertions.assertThat;

import bot.chatbot.Risk;
import java.util.List;
import java.util.Random;
import java.util.random.RandomGenerator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Tag(Risk.ANSWERS)
class AnswerBookTest {

    private static final String RUPEE = "The Sri Lankan rupee.";
    private static final List<Topic> TOPICS = List.of(
            new Topic(List.of("What currency is used in Sri Lanka?", "currency"), List.of(RUPEE)),
            new Topic(List.of("What is the capital of France?"), List.of("Paris.")),
            new Topic(List.of("hello"), List.of("Hi!", "Hello!", "Ayubowan!")));

    @ParameterizedTest
    @DisplayName("The same question is found, however it is typed")
    @ValueSource(
            strings = {
                "What currency is used in Sri Lanka?",
                "what currency is used in sri lanka",
                "  WHAT   currency is used in Sri Lanka ?!  ",
                "Currency"
            })
    void findsTheSameQuestion(String typed) {
        assertThat(book().answerTo(Question.of(typed))).contains(RUPEE);
    }

    @ParameterizedTest
    @DisplayName("A question in slightly other words is found too")
    @ValueSource(strings = {"Which currency do they use in Sri Lanka?", "what is the currency in sri lanka"})
    void findsNearlyTheSameQuestion(String typed) {
        assertThat(book().answerTo(Question.of(typed))).contains(RUPEE);
    }

    @ParameterizedTest
    @DisplayName("A question about something else gets no answer, because a wrong one is worse")
    @ValueSource(
            strings = {
                "What is the capital of Sri Lanka?",
                "What currency is used in France?",
                "Which beaches are in Sri Lanka?",
                "What is the time?",
                "123"
            })
    void doesNotGuess(String typed) {
        assertThat(book().answerTo(Question.of(typed))).isEmpty();
    }

    @Test
    @DisplayName("Every answer of a topic can come up")
    void choosesAmongAllAnswers() {
        RandomGenerator alwaysTheLast = new Random() {
            private static final long serialVersionUID = 1L;

            @Override
            public int nextInt(int bound) {
                return bound - 1;
            }
        };

        var answer = new AnswerBook(TOPICS, alwaysTheLast).answerTo(Question.of("hello"));

        assertThat(answer).contains("Ayubowan!");
    }

    private static AnswerBook book() {
        return new AnswerBook(TOPICS, new Random());
    }
}
