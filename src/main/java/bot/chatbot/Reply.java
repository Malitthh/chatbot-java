package bot.chatbot;

/** What the bot says, and whether the chat ends after it. */
public record Reply(String text, boolean goodbye) {

    static Reply of(String text) {
        return new Reply(text, false);
    }
}
