package bot.chatbot;

import bot.chatbot.answers.AnswerBook;
import bot.chatbot.answers.Question;
import bot.chatbot.answers.UnknownQuestions;
import bot.chatbot.weather.WeatherClient;
import bot.chatbot.weather.WeatherUnavailableException;
import java.io.IOException;
import java.util.Set;

/** Decides what to reply to one line. It doesn't know about the keyboard, the screen or the internet. */
public final class Chatbot {

    static final String EMPTY_LINE = "Please type a question, or help to see what I know.";
    static final String GOODBYE = "See you soon!";
    static final String NO_WEATHER = "I can't reach the weather service right now. Please try again later.";
    static final String SAVED =
            "I don't know that yet. I wrote your question down, so that somebody can add the answer.";
    static final String NOT_SAVED = "I don't know that yet, and I couldn't write your question down.";

    private static final Set<String> EXIT_WORDS = Set.of("exit", "quit", "bye");
    // "wheather" is how many people type it.
    private static final Set<String> WEATHER_WORDS = Set.of(
            "weather",
            "check weather today",
            "check wheather today",
            "how is the weather",
            "how is the weather today",
            "what is the weather today");

    private final AnswerBook answers;
    private final WeatherClient weather;
    private final UnknownQuestions unknown;

    public Chatbot(AnswerBook answers, WeatherClient weather, UnknownQuestions unknown) {
        this.answers = answers;
        this.weather = weather;
        this.unknown = unknown;
    }

    public Reply replyTo(String line) {
        Question question = Question.of(line);
        if (question.isEmpty()) {
            return Reply.of(EMPTY_LINE);
        }
        if (EXIT_WORDS.contains(question.text())) {
            return new Reply(GOODBYE, true);
        }
        if (question.text().equals("help")) {
            return Reply.of(help());
        }
        if (WEATHER_WORDS.contains(question.text())) {
            return Reply.of(weather());
        }
        return Reply.of(answers.answerTo(question).orElseGet(() -> writeDown(question)));
    }

    private String help() {
        return "You can ask me:\n  "
                + String.join("\n  ", answers.examples())
                + "\nType weather for the weather in Colombo, or exit to leave.";
    }

    private String weather() {
        try {
            return "In Colombo it is " + weather.now().description() + ".";
        } catch (WeatherUnavailableException e) {
            return NO_WEATHER;
        }
    }

    private String writeDown(Question question) {
        try {
            unknown.save(question);
            return SAVED;
        } catch (IOException e) {
            return NOT_SAVED;
        }
    }
}
