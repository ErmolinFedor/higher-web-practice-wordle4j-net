package ru.yandex.practicum.exceptions;

public class WordleGameNoSuggestionsFoundException extends WordleGameException {

  public WordleGameNoSuggestionsFoundException(String msg) {
    super(msg);
  }
}
