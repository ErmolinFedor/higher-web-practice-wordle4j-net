package ru.yandex.practicum.service;

public class WordleServerClientResult {

    private String username;
    private Integer steps;
    private boolean isGetHint;
    private boolean isWin;

    public WordleServerClientResult() {
    }

    public void setSteps(Integer steps) {
        this.steps = steps;
    }

    public void setGetHint(boolean getHint) {
        isGetHint = getHint;
    }

    public void setWin(boolean win) {
        isWin = win;
    }

    public Integer getSteps() {
        return steps;
    }

    public boolean isGetHint() {
        return isGetHint;
    }

    public boolean isWin() {
        return isWin;
    }

    public WordleServerClientResult(String username, Integer steps, boolean isGetHint,
        boolean isWin) {
        this.username = username;
        this.steps = steps;
        this.isGetHint = isGetHint;
        this.isWin = isWin;
    }

    public WordleServerClientResult(String username) {
        this.username = username;
    }


    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }
}
