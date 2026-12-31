package bot.chatbot.weather;

/** The weather service didn't answer, or not in a way that we understand. */
public class WeatherUnavailableException extends Exception {

    private static final long serialVersionUID = 1L;

    public WeatherUnavailableException(String reason) {
        super(reason);
    }

    public WeatherUnavailableException(String reason, Throwable cause) {
        super(reason, cause);
    }
}
