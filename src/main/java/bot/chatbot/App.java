package bot.chatbot;

import bot.chatbot.answers.AnswerBook;
import bot.chatbot.answers.QuestionFile;
import bot.chatbot.answers.UnknownQuestions;
import bot.chatbot.weather.OpenMeteoClient;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.http.HttpClient;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.Random;

/** Starts the chat in the console. This is the only place that puts the real parts together. */
public final class App {

    private static final Path UNKNOWN_QUESTIONS = Path.of("unknown-questions.txt");

    private App() {}

    public static void main(String[] args) throws IOException {
        HttpClient http =
                HttpClient.newBuilder().connectTimeout(OpenMeteoClient.PATIENCE).build();
        Chatbot bot = new Chatbot(
                new AnswerBook(QuestionFile.load(), new Random()),
                new OpenMeteoClient(http, OpenMeteoClient.OPEN_METEO, OpenMeteoClient.PATIENCE),
                new UnknownQuestions(UNKNOWN_QUESTIONS));
        BufferedReader keyboard = new BufferedReader(new InputStreamReader(System.in, Charset.defaultCharset()));
        new Conversation(bot, keyboard, System.out).run();
    }
}
