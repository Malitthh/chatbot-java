package bot.chatbot.weather;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.SerializedName;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;

/** Asks open-meteo.com for the weather in Colombo. The service is free and needs no key. */
public final class OpenMeteoClient implements WeatherClient {

    public static final URI OPEN_METEO = URI.create("https://api.open-meteo.com");
    public static final Duration PATIENCE = Duration.ofSeconds(5);

    private static final String COLOMBO_NOW =
            "/v1/forecast?latitude=6.93&longitude=79.85&current=temperature_2m,weather_code";
    private static final int OK = 200;

    private final HttpClient http;
    private final HttpRequest request;

    /** The address and the patience come from outside, so a test can use its own server and doesn't wait long. */
    public OpenMeteoClient(HttpClient http, URI server, Duration patience) {
        this.http = http;
        this.request = HttpRequest.newBuilder(server.resolve(COLOMBO_NOW))
                .timeout(patience)
                .build();
    }

    @Override
    public Weather now() throws WeatherUnavailableException {
        HttpResponse<String> response = send();
        if (response.statusCode() != OK) {
            throw new WeatherUnavailableException("The weather service answered " + response.statusCode());
        }
        return read(response.body());
    }

    private HttpResponse<String> send() throws WeatherUnavailableException {
        try {
            return http.send(request, BodyHandlers.ofString());
        } catch (IOException e) {
            throw new WeatherUnavailableException("The weather service can't be reached", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new WeatherUnavailableException("The question to the weather service was stopped", e);
        }
    }

    private static Weather read(String body) throws WeatherUnavailableException {
        try {
            Forecast forecast = new Gson().fromJson(body, Forecast.class);
            if (forecast == null || forecast.current == null || forecast.current.isIncomplete()) {
                throw new WeatherUnavailableException("The answer has no weather in it");
            }
            return new Weather(forecast.current.celsius, forecast.current.code);
        } catch (JsonParseException e) {
            throw new WeatherUnavailableException("The answer is not JSON", e);
        }
    }

    private record Forecast(Current current) {}

    private record Current(
            @SerializedName("temperature_2m") Double celsius,
            @SerializedName("weather_code") Integer code) {

        boolean isIncomplete() {
            return celsius == null || code == null;
        }
    }
}
