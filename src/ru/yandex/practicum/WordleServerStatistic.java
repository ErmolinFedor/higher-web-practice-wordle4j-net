package ru.yandex.practicum;

import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.List;

public class WordleServerStatistic {

    private int start = 0;

    private List<WordleServerStatisticItem> rating = new ArrayList<>();

    public List<WordleServerStatisticItem> getRating() {
        return rating;
    }

    public void setRating(List<WordleServerStatisticItem> rating) {
        this.rating = rating;
    }

    public int getStart() {
        return start;
    }

    public void setStart(int start) {
        this.start = start;
    }

    public static class WordleServerStatisticItem {

        private String username;

        private Integer count;

        public WordleServerStatisticItem(String username, int count) {
            this.username = username;
            this.count = count;
        }

        public WordleServerStatisticItem() {

        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public Integer getCount() {
            return count;
        }

        public void setCount(Integer count) {
            this.count = count;
        }

        public void incCount() {
            count++;
        }
    }

    public static class WordleServerStatisticItemTypeToken extends TypeToken<WordleServerStatisticItem> {}
}


