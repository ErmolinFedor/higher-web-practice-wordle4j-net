package ru.yandex.practicum;

public class WordleServerClientResult {

    private String username;

    public WordleServerClientResult() {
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
