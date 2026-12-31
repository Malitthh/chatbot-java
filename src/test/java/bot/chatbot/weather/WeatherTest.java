package bot.chatbot.weather;

import static org.assertj.core.api.Assertions.assertThat;

import bot.chatbot.Risk;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@Tag(Risk.WEATHER)
class WeatherTest {

    @ParameterizedTest
    @DisplayName("The numbers of the service become words, and an unknown code is left out")
    @CsvSource({
        "30.0,  0, 30 degrees with a clear sky",
        "27.4, 63, 27 degrees with rain",
        "27.5, 95, 28 degrees with a thunderstorm",
        "26.0, 71, 26 degrees"
    })
    void describesTheWeather(double celsius, int code, String expected) {
        assertThat(new Weather(celsius, code).description()).isEqualTo(expected);
    }
}
