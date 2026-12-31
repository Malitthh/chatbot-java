package bot.chatbot.answers;

import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.random.RandomGenerator;

/**
 * Finds the answer to a question. First it looks for the same question, then for one that is nearly the same.
 * It would rather find nothing than give the answer to another question.
 */
public final class AnswerBook {

    private static final int FEWEST_SHARED_WORDS = 2;
    private static final double NEARLY_THE_SAME = 0.6;

    private final List<Topic> topics;
    private final Map<Question, Topic> topicOf = new LinkedHashMap<>();
    private final RandomGenerator random;

    public AnswerBook(List<Topic> topics, RandomGenerator random) {
        this.topics = List.copyOf(topics);
        this.random = random;
        topics.forEach(topic -> topic.questions().forEach(question -> topicOf.put(Question.of(question), topic)));
    }

    public Optional<String> answerTo(Question question) {
        return Optional.ofNullable(topicOf.get(question))
                .or(() -> nearest(question))
                .map(topic -> topic.answers().get(random.nextInt(topic.answers().size())));
    }

    /** Questions to show to a person who doesn't know what to ask. */
    public List<String> examples() {
        return topics.stream()
                .map(topic -> topic.questions().get(0))
                .filter(question -> question.endsWith("?"))
                .toList();
    }

    private Optional<Topic> nearest(Question question) {
        Set<String> words = question.topicWords();
        return topicOf.keySet().stream()
                .filter(known -> likeness(words, known.topicWords()) >= NEARLY_THE_SAME)
                .max(Comparator.comparingDouble(known -> likeness(words, known.topicWords())))
                .map(topicOf::get);
    }

    /** From 0 to 1: the words that both questions have, as a part of all their words. */
    private static double likeness(Set<String> first, Set<String> second) {
        Set<String> shared = new HashSet<>(first);
        shared.retainAll(second);
        if (shared.size() < FEWEST_SHARED_WORDS) {
            return 0;
        }
        return (double) shared.size() / (first.size() + second.size() - shared.size());
    }
}
