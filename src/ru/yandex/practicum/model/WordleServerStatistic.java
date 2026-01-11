package ru.yandex.practicum.model;

import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.List;

public class WordleServerStatistic {

    private List<WordleServerStatisticItem> rating = new ArrayList<>();

    public List<WordleServerStatisticItem> getRating() {
        return rating;
    }

    public void setRating(List<WordleServerStatisticItem> rating) {
        this.rating = rating;
    }

    public static class WordleServerStatisticItem {

        private String username;

        private Integer rate;
        private Integer count;
        private Integer countWin = 0;
        private Integer countHint = 0;
        private Integer countSteps = 0;
        private Integer avrSteps = 0;
        private Integer steps;
        private boolean isGetHint;
        private boolean isWin;

        public WordleServerStatisticItem(String username, Integer count, Integer steps,
            boolean isGetHint, boolean isWin) {
            this.username = username;
            this.count = count;
            this.steps = steps;
            this.isGetHint = isGetHint;
            this.isWin = isWin;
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

        public void incStatistic(Integer steps, boolean isGetHint, boolean isWin) {
            this.isWin = isWin;
            this.steps = steps;
            count++;
            if (isWin) countWin++;
            if (isGetHint) countHint++;
            countSteps += steps;
            avrSteps = countSteps / count;
        }

        public Integer getCountWin() {
            return countWin;
        }

        public Integer getCountHint() {
            return countHint;
        }

        public Integer getCountSteps() {
            return countSteps;
        }

        public Integer getAvrSteps() {
            return avrSteps;
        }

        public boolean isGetHint() {
            return isGetHint;
        }

        public void setRate(Integer rate) {
            this.rate = rate;
        }

        public Integer getRate() {
            return rate;
        }
    }

    public static class WordleServerStatisticItemTypeToken extends TypeToken<WordleServerStatisticItem> {}
}