package ru.yandex.practicum.loader;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import ru.yandex.practicum.model.WordleServerStatistic;

public class WordleServerStatisticLoader {

    private final String jsonDatabaseFile;

    public WordleServerStatisticLoader(String jsonDatabaseFile) {
        this.jsonDatabaseFile = jsonDatabaseFile;
    }

    public WordleServerStatistic load() throws IOException {
        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
        if(!new File(jsonDatabaseFile).exists()) {
            return new WordleServerStatistic();
        }
        try (BufferedReader br = new BufferedReader(new FileReader(jsonDatabaseFile))) {
            return gson.fromJson(br, new WordleServerStatisticTypeToken().getType());
        }
    }

    public void save(WordleServerStatistic statistic) throws IOException {
        Gson gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(jsonDatabaseFile))) {
            gson.toJson(statistic, bw);
        }
    }

    public static class WordleServerStatisticTypeToken extends TypeToken<WordleServerStatistic> {}

}
