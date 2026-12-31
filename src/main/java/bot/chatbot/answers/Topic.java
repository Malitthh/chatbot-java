package bot.chatbot.answers;

import java.util.List;

/** One thing the bot knows: the ways to ask for it, and the answers to choose from. */
public record Topic(List<String> questions, List<String> answers) {

    public Topic {
        questions = List.copyOf(questions);
        answers = List.copyOf(answers);
    }
}
