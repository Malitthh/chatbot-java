package bot.chatbot.weather;

import java.util.Map;

/** The weather at one moment, with the code that weather services use for the sky. */
public record Weather(double celsius, int code) {

    // The WMO codes, as explained on https://open-meteo.com/en/docs
    private static final Map<Integer, String> SKY = Map.ofEntries(
            Map.entry(0, "a clear sky"),
            Map.entry(1, "a mostly clear sky"),
            Map.entry(2, "some clouds"),
            Map.entry(3, "a cloudy sky"),
            Map.entry(45, "fog"),
            Map.entry(48, "fog"),
            Map.entry(51, "light drizzle"),
            Map.entry(53, "drizzle"),
            Map.entry(55, "heavy drizzle"),
            Map.entry(61, "light rain"),
            Map.entry(63, "rain"),
            Map.entry(65, "heavy rain"),
            Map.entry(80, "light rain showers"),
            Map.entry(81, "rain showers"),
            Map.entry(82, "heavy rain showers"),
            Map.entry(95, "a thunderstorm"),
            Map.entry(96, "a thunderstorm with hail"),
            Map.entry(99, "a thunderstorm with heavy hail"));

    /** For example: 28 degrees with light rain. A code for snow or ice isn't in the list, so it is left out. */
    public String description() {
        String degrees = Math.round(celsius) + " degrees";
        return SKY.containsKey(code) ? degrees + " with " + SKY.get(code) : degrees;
    }
}
