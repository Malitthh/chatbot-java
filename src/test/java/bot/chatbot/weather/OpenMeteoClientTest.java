package bot.chatbot.weather;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import bot.chatbot.Risk;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Talks to a small server on this computer, which plays the weather service. So no test needs the internet. */
class OpenMeteoClientTest {

    private static final Duration LONG_ENOUGH = Duration.ofSeconds(5);
    private static final Duration SHORT = Duration.ofMillis(300);
    private static final String SUNNY = "{\"current\": {\"temperature_2m\": 30.4, \"weather_code\": 0}}";

    private HttpServer server;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.start();
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    @Tag(Risk.WEATHER)
    @DisplayName("Temperature and sky come from the answer of the service")
    void readsTheWeather() throws WeatherUnavailableException {
        serverAnswers(200, SUNNY);

        assertThat(client(LONG_ENOUGH).now()).isEqualTo(new Weather(30.4, 0));
    }

    @Test
    @Tag(Risk.WEATHER)
    @DisplayName("The question is about Colombo")
    void asksForColombo() throws WeatherUnavailableException {
        var question = serverAnswers(200, SUNNY);

        client(LONG_ENOUGH).now();

        assertThat(question.get()).contains("latitude=6.93", "longitude=79.85", "temperature_2m,weather_code");
    }

    @ParameterizedTest
    @Tag(Risk.OFFLINE)
    @DisplayName("An answer that makes no sense is reported and never shown as weather")
    @CsvSource(delimiter = '|', textBlock = """
                    500 | {}                                   | The weather service answered 500
                    429 | {}                                   | The weather service answered 429
                    200 | ''                                   | The answer has no weather in it
                    200 | {}                                   | The answer has no weather in it
                    200 | {"current": {"temperature_2m": 30}}  | The answer has no weather in it
                    200 | <html>Sorry</html>                   | The answer is not JSON
                    """)
    void reportsAWrongAnswer(int status, String body, String reason) {
        serverAnswers(status, body);

        assertThatExceptionOfType(WeatherUnavailableException.class)
                .isThrownBy(client(LONG_ENOUGH)::now)
                .withMessage(reason);
    }

    @Test
    @Timeout(2)
    @Tag(Risk.OFFLINE)
    @DisplayName("Nobody waits forever for a service that doesn't answer")
    void givesUpWaiting() {
        var endOfTest = new CountDownLatch(1);
        server.createContext("/", exchange -> {
            try {
                endOfTest.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            exchange.close();
        });

        assertThatExceptionOfType(WeatherUnavailableException.class)
                .isThrownBy(client(SHORT)::now)
                .withMessage("The weather service can't be reached");
        endOfTest.countDown();
    }

    @Test
    @Tag(Risk.OFFLINE)
    @DisplayName("A service that is down is reported")
    void reportsAMissingServer() {
        var client = client(LONG_ENOUGH);
        server.stop(0);

        assertThatExceptionOfType(WeatherUnavailableException.class)
                .isThrownBy(client::now)
                .withMessage("The weather service can't be reached");
    }

    private AtomicReference<String> serverAnswers(int status, String body) {
        var question = new AtomicReference<String>();
        server.createContext("/v1/forecast", exchange -> {
            question.set(exchange.getRequestURI().getQuery());
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        return question;
    }

    private OpenMeteoClient client(Duration patience) {
        var address = URI.create("http://127.0.0.1:" + server.getAddress().getPort());
        return new OpenMeteoClient(HttpClient.newHttpClient(), address, patience);
    }
}
