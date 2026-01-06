package ru.yandex.practicum.service.http;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import ru.yandex.practicum.service.WordleServerClientResult;
import ru.yandex.practicum.model.WordleServerStatistic;
import ru.yandex.practicum.loader.WordleServerStatisticLoader.WordleServerStatisticTypeToken;

public class WordleServerClient {

    private final String host;
    private final int port;
    private final HttpClient httpClient;
    private final PrintWriter log;

    public WordleServerClient(PrintWriter log, String host, int port) {
        this.host = host;
        this.port = port;
        this.log = log;
        httpClient = HttpClient.newHttpClient();
    }

    public void sendResult(WordleServerClientResult result) throws IOException, InterruptedException {
        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
        String body = gson.toJson(result);

        URI resultURI = URI.create(String.format("http://%s:%s/api/statistic", host, port));
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder();
        HttpRequest httpRequest = requestBuilder.uri(resultURI).version(HttpClient.Version.HTTP_1_1).POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8)).build();

        HttpResponse.BodyHandler<String> handler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> httpResponse = httpClient.send(httpRequest, handler);
        if(httpResponse.statusCode() != 200) {
            throw new RuntimeException("Failed : HTTP error code : " + httpResponse.statusCode());
        }
    }

    public WordleServerStatistic getStatistic(String username) throws IOException, InterruptedException {
        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();

        URI uri = URI.create(String.format("http://%s:%s/api/statistic?username=%s", host, port, username));
        HttpRequest.Builder requestBuilder = HttpRequest.newBuilder();
        HttpRequest httpRequest = requestBuilder.uri(uri).version(HttpClient.Version.HTTP_1_1).GET().build();

        HttpResponse.BodyHandler<String> handler = HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8);
        HttpResponse<String> httpResponse = httpClient.send(httpRequest, handler);
        if(httpResponse.statusCode() == 200) {
            WordleServerStatistic statistic = gson.fromJson(httpResponse.body(), new WordleServerStatisticTypeToken().getType());
            return statistic;
        } else {
            throw new RuntimeException("Failed : HTTP error code : " + httpResponse.statusCode());
        }
    }

    public static class WordleServerClientResultTypeToken extends TypeToken<WordleServerClientResult> {}
}
