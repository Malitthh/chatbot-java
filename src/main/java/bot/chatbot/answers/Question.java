package bot.chatbot.answers;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/** What a person typed, without the differences that don't matter: capitals, extra spaces and the ? at the end. */
public record Question(String text) {

    // Words that nearly every question has. They say nothing about its topic.
    private static final Set<String> SMALL_WORDS = Set.of(
            "a", "an", "and", "are", "at", "can", "do", "does", "for", "how", "i", "in", "is", "it", "me", "my", "of",
            "on", "the", "they", "to", "was", "we", "what", "where", "which", "who", "you", "your");

    public static Question of(String typed) {
        String text = typed.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").replaceAll("[ .!?]+$", "");
        return new Question(text.strip());
    }

    public boolean isEmpty() {
        return text.isEmpty();
    }

    /** The words that say what the question is about. */
    Set<String> topicWords() {
        return Arrays.stream(text.split("[^\\p{L}\\p{N}']+"))
                .filter(word -> !word.isEmpty() && !SMALL_WORDS.contains(word))
                .collect(Collectors.toUnmodifiableSet());
    }
}
