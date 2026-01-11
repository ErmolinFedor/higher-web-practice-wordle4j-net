package ru.yandex.practicum;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.model.WordleServerStatistic.WordleServerStatisticItem;
import ru.yandex.practicum.service.http.WordleServer;

public class WordleHttpServerTest {
  private WordleServer wordleServer;
  private HttpClient client;
  private final URI url = URI.create("http://localhost:8080/api/statistic?username=test");
  private WordleServerStatisticItem item;
  private Gson gson;

  @BeforeEach
    void start() throws IOException {
    wordleServer = new WordleServer(8080);
      wordleServer.run();
    client = HttpClient.newHttpClient();
    item = new WordleServerStatisticItem("test", 1, 2, true, true);
    gson = new GsonBuilder()
        .setPrettyPrinting()
        .create();
  }

  @AfterEach
  void stop() {
    wordleServer.stop();
  }

  @Test
  void getTest() throws IOException, InterruptedException {
    HttpRequest request = getHttpRequest(url);
    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
    assertEquals(200, response.statusCode());
    assertNotNull(response);
  }

  @Test
  void postTest() throws IOException, InterruptedException {
    String exp = gson.toJson(item);
    HttpRequest request = postHttpRequest(url, exp);
    HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
    assertEquals(200, response.statusCode());
    assertNotNull(response);
  }

  private HttpRequest postHttpRequest(URI url, String body) {
    return HttpRequest.newBuilder().uri(url)
        .POST(HttpRequest.BodyPublishers.ofString(body)).build();
  }

  private HttpRequest getHttpRequest(URI url) {
    return HttpRequest.newBuilder().uri(url).GET().build();
  }
}
