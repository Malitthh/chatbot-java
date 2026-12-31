package bot.chatbot.weather;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.http.HttpClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Asks the real service. The other tests use a server that we wrote, and that one can't notice a change there. */
@Tag("live")
class OpenMeteoLiveTest {

    @Test
    @DisplayName("The real service still answers in the way that we read it")
    void realServiceAnswers() throws WeatherUnavailableException {
        var client =
                new OpenMeteoClient(HttpClient.newHttpClient(), OpenMeteoClient.OPEN_METEO, OpenMeteoClient.PATIENCE);

        var weather = client.now();

        assertThat(weather.celsius()).as("temperature in Colombo").isBetween(10.0, 45.0);
        assertThat(weather.code()).as("WMO code").isBetween(0, 99);
    }
}
