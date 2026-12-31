package bot.chatbot;

import static org.assertj.core.api.Assertions.assertThat;

import bot.chatbot.answers.AnswerBook;
import bot.chatbot.answers.Topic;
import bot.chatbot.answers.UnknownQuestions;
import bot.chatbot.weather.Weather;
import bot.chatbot.weather.WeatherClient;
import bot.chatbot.weather.WeatherUnavailableException;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Whole conversations: what a person types goes in, and what they see comes out. Only the weather is made up. */
class ConversationTest {

    private static final int LIGHT_RAIN = 61;
    private static final WeatherClient RAINY = () -> new Weather(27.6, LIGHT_RAIN);
    private static final WeatherClient OFFLINE = () -> {
        throw new WeatherUnavailableException("no network");
    };
    private static final List<Topic> TOPICS =
            List.of(new Topic(List.of("What is the capital of France?"), List.of("Paris.")));

    @TempDir
    private Path folder;

    @Test
    @Tag(Risk.CHAT)
    @DisplayName("The bot greets, answers each line and says goodbye")
    void holdsAConversation() throws IOException {
        var screen = chat(RAINY, "what is the capital of france", "exit");

        assertThat(screen)
                .containsExactly(
                        "Welcome to Travel Bot. Type help to see what I know, or exit to leave.",
                        "Human: Robot: Paris.",
                        "Human: Robot: See you soon!");
    }

    @ParameterizedTest
    @Tag(Risk.CHAT)
    @DisplayName("A line without a question doesn't end the chat")
    @ValueSource(strings = {"", "   ", "?", "...!?"})
    void survivesALineWithoutAQuestion(String line) throws IOException {
        var screen = chat(RAINY, line, "what is the capital of france", "exit");

        assertThat(screen).contains("Human: Robot: " + Chatbot.EMPTY_LINE, "Human: Robot: Paris.");
    }

    @ParameterizedTest
    @Tag(Risk.CHAT)
    @DisplayName("Nothing is answered after a goodbye")
    @ValueSource(strings = {"exit", "EXIT", "bye!", "quit"})
    void leavesAfterAGoodbye(String goodbye) throws IOException {
        var screen = chat(RAINY, goodbye, "what is the capital of france");

        assertThat(screen).endsWith("Human: Robot: " + Chatbot.GOODBYE);
    }

    @Test
    @Tag(Risk.CHAT)
    @DisplayName("Closing the input ends the chat without an error")
    void endsWhenTheInputCloses() throws IOException {
        assertThat(chat(RAINY)).endsWith("Human: Robot: " + Chatbot.GOODBYE);
    }

    @Test
    @Tag(Risk.CHAT)
    @DisplayName("Help shows what a person can ask")
    void helpShowsQuestions() throws IOException {
        assertThat(chat(RAINY, "help")).contains("  What is the capital of France?");
    }

    @Test
    @Tag(Risk.WEATHER)
    @DisplayName("The weather is told in words")
    void tellsTheWeather() throws IOException {
        assertThat(chat(RAINY, "How is the weather?"))
                .contains("Human: Robot: In Colombo it is 28 degrees with light rain.");
    }

    @Test
    @Tag(Risk.OFFLINE)
    @DisplayName("Without a network the bot says so, and still answers the other questions")
    void worksWithoutANetwork() throws IOException {
        var screen = chat(OFFLINE, "weather", "what is the capital of france");

        assertThat(screen).contains("Human: Robot: " + Chatbot.NO_WEATHER, "Human: Robot: Paris.");
    }

    @Test
    @Tag(Risk.LEARNING)
    @DisplayName("An unknown question is written down")
    void writesDownAnUnknownQuestion() throws IOException {
        var screen = chat(RAINY, "Is there a night train?");

        assertThat(screen).contains("Human: Robot: " + Chatbot.SAVED);
        assertThat(folder.resolve("unknown.txt")).hasContent("is there a night train");
    }

    @Test
    @Tag(Risk.LEARNING)
    @DisplayName("The bot doesn't promise to remember a question that it couldn't write down")
    void admitsWhenItCannotWrite() throws IOException {
        Path missingFolder = folder.resolve("missing").resolve("unknown.txt");

        assertThat(chatWithNotesIn(missingFolder, RAINY, "Is there a night train?"))
                .contains("Human: Robot: " + Chatbot.NOT_SAVED);
    }

    private List<String> chat(WeatherClient weather, String... lines) throws IOException {
        return chatWithNotesIn(folder.resolve("unknown.txt"), weather, lines);
    }

    private static List<String> chatWithNotesIn(Path notes, WeatherClient weather, String... lines) throws IOException {
        var bot = new Chatbot(new AnswerBook(TOPICS, new Random()), weather, new UnknownQuestions(notes));
        var keyboard = new BufferedReader(new StringReader(String.join("\n", lines) + (lines.length > 0 ? "\n" : "")));
        var screen = new ByteArrayOutputStream();

        new Conversation(bot, keyboard, new PrintStream(screen, true, StandardCharsets.UTF_8)).run();

        return screen.toString(StandardCharsets.UTF_8).lines().toList();
    }
}
