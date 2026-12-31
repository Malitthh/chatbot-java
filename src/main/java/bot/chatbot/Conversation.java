package bot.chatbot;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;

/** The loop between a person and the bot: read a line, print the reply, until one of them leaves. */
public final class Conversation {

    private static final String WELCOME = "Welcome to Travel Bot. Type help to see what I know, or exit to leave.";

    private final Chatbot bot;
    private final BufferedReader in;
    private final PrintStream out;

    public Conversation(Chatbot bot, BufferedReader in, PrintStream out) {
        this.bot = bot;
        this.in = in;
        this.out = out;
    }

    public void run() throws IOException {
        out.println(WELCOME);
        boolean talking = true;
        while (talking) {
            out.print("Human: ");
            out.flush();
            String line = in.readLine();
            // No line means that the input was closed, with Ctrl+D or Ctrl+Z. That is a way to leave, not an error.
            Reply reply = line == null ? new Reply(Chatbot.GOODBYE, true) : bot.replyTo(line);
            out.println("Robot: " + reply.text());
            talking = !reply.goodbye();
        }
    }
}
