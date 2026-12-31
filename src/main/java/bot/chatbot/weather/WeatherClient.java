package bot.chatbot.weather;

/** Knows the weather. The chat depends on this and not on a web service, so a test can use a made-up weather. */
@FunctionalInterface
public interface WeatherClient {

    Weather now() throws WeatherUnavailableException;
}
