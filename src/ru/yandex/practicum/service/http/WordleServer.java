package ru.yandex.practicum.service.http;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import ru.yandex.practicum.service.http.WordleServerClient.WordleServerClientResultTypeToken;
import ru.yandex.practicum.service.WordleServerClientResult;
import ru.yandex.practicum.model.WordleServerStatistic;
import ru.yandex.practicum.model.WordleServerStatistic.WordleServerStatisticItem;
import ru.yandex.practicum.loader.WordleServerStatisticLoader;

public class WordleServer {

    public static final String DB_JSON = "stats.json";

    public final int port;
    private final WordleServerStatisticLoader loader;
    private HttpServer httpServer;

    public static void main(String[] args) throws IOException {
        WordleServer server = new WordleServer(8080);
        server.run();
    }

    public WordleServer(int port) {
        this.port = port;
        this.loader = new WordleServerStatisticLoader(DB_JSON);
    }

    public void run() throws IOException {
        httpServer = HttpServer.create();
        httpServer.bind(new InetSocketAddress(8080), 0);
        httpServer.createContext("/api/statistic", new WordleServerStatisticHandler(this));
        httpServer.start();
        System.out.println("Wordle Server Started");
    }

    private WordleServerStatisticItem postStatistics(WordleServerClientResult result) throws IOException {
        WordleServerStatistic statistic = loader.load();
        Optional<WordleServerStatistic.WordleServerStatisticItem> oldItem =
            statistic.getRating().stream()
                .filter(item -> item.getUsername().equalsIgnoreCase(result.getUsername()))
                .findFirst();
        WordleServerStatistic.WordleServerStatisticItem item;
        if (oldItem.isPresent()) {
            item = oldItem.get();
        } else {
            item = new WordleServerStatistic.WordleServerStatisticItem(result.getUsername(), 0,
                result.getSteps(),  result.isGetHint(), result.isWin());
            statistic.getRating().add(item);
        }
        item.incStatistic(result.getSteps(),  result.isGetHint(), result.isWin());
        AtomicInteger counter = new AtomicInteger(1);
        statistic.setRating(statistic.getRating().stream()
            .sorted(Comparator
                .comparing(WordleServerStatisticItem::getCountWin).reversed()
                .thenComparing(WordleServerStatisticItem::getCountHint)
                .thenComparing(WordleServerStatisticItem::getAvrSteps)
            )
            .peek(i -> i.setRate(counter.getAndIncrement()))
            .collect(Collectors.toList()));
        loader.save(statistic);
        return item;
    }

    private WordleServerStatistic getStatisticForUser(String username) throws IOException {
        WordleServerStatistic statistic = loader.load();
        if (statistic.getRating().size() > 10) {
            WordleServerStatisticItem targetUser = null;
            if (username != null && !username.trim().isEmpty()) {
                targetUser = statistic.getRating().stream()
                    .filter(item -> item.getUsername().equalsIgnoreCase(username.trim()))
                    .findFirst()
                    .orElse(null);
            }

            List<WordleServerStatisticItem> top10 = new ArrayList<>(statistic.getRating().stream()
                .limit(10)
                .toList());
            if (targetUser != null && !top10.contains(targetUser)) {
                top10.add(targetUser);
            }
            statistic.setRating(top10);

        }

        return statistic;
    }

    public static class WordleServerStatisticHandler implements HttpHandler {

        private final WordleServer server;

        public WordleServerStatisticHandler(WordleServer server){
            this.server = server;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            switch (exchange.getRequestMethod()) {
                case "POST":
                    exchange.sendResponseHeaders(200, 0);
                    handlePostStatistics(exchange.getRequestBody(), exchange.getResponseBody());
                    exchange.getResponseBody().close();
                    break;
                case "GET":
                    exchange.sendResponseHeaders(200, 0);
                    handleGetStatistics(exchange.getRequestURI(), exchange.getResponseBody());
                    exchange.getResponseBody().close();
                    break;
                default:
                    System.out.println("unknown method: " + exchange.getRequestMethod());
                    exchange.sendResponseHeaders(405, -1);
            }
            exchange.close();
        }

        private void handleGetStatistics(URI requestURI, OutputStream responseBody) throws IOException {
            Gson gson = new GsonBuilder()
                    .setPrettyPrinting()
                    .create();
            Map<String, List<String>> params = splitQuery(requestURI.getQuery());
            WordleServerStatistic statistic = server.getStatisticForUser(params.get("username").getFirst());
            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(responseBody, StandardCharsets.UTF_8))) {
                gson.toJson(statistic, writer);
            }
        }

        private void handlePostStatistics(InputStream requestBody, OutputStream responseBody) throws IOException {
            Gson gson = new GsonBuilder()
                    .setPrettyPrinting()
                    .create();
            WordleServerClientResult result = gson.fromJson(new InputStreamReader(requestBody, StandardCharsets.UTF_8), new WordleServerClientResultTypeToken().getType());
            WordleServerStatistic.WordleServerStatisticItem item = server.postStatistics(result);
            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(responseBody, StandardCharsets.UTF_8))) {
                gson.toJson(item, writer);
            }
        }

        public static Map<String, List<String>> splitQuery(String query) throws UnsupportedEncodingException {
            final Map<String, List<String>> query_pairs = new LinkedHashMap<String, List<String>>();
            final String[] pairs = query.split("&");
            for (String pair : pairs) {
                final int idx = pair.indexOf("=");
                final String key = idx > 0 ? URLDecoder.decode(pair.substring(0, idx), StandardCharsets.UTF_8) : pair;
                if (!query_pairs.containsKey(key)) {
                    query_pairs.put(key, new LinkedList<String>());
                }
                final String value = idx > 0 && pair.length() > idx + 1 ? URLDecoder.decode(pair.substring(idx + 1), StandardCharsets.UTF_8) : null;
                query_pairs.get(key).add(value);
            }
            return query_pairs;
        }
    }

    public void stop() {
        httpServer.stop(0);
        System.out.println("Server stopped");
    }
}
