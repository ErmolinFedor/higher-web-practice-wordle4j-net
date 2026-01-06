package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.PrintWriter;
import ru.yandex.practicum.app.Wordle;
import ru.yandex.practicum.exceptions.WordleGameException;
import ru.yandex.practicum.exceptions.WordleGameWrongWordException;
import ru.yandex.practicum.loader.WordleDictionaryLoader;
import ru.yandex.practicum.model.WordleDictionary;
import ru.yandex.practicum.service.WordleGame;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class WordleGameTest {

    private static PrintWriter log;
    private static WordleDictionary dictionary;

    private WordleGame game;

    @BeforeAll
    static void loadWords() throws IOException, WordleGameWrongWordException {
        log = new PrintWriter(System.out, true);
        WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
        dictionary = loader.loadDictionaryFromFile(Wordle.WORDS_FILE);
    }

    @BeforeEach
    void setUp() throws WordleGameWrongWordException {
        game = new WordleGame(log, dictionary);
        game.reset();
    }

    @Test
    void guessWordWithSomeStateTest() throws WordleGameException {
        game.setAnswer("стоик");
        game.setGuessWords();
        game.setOkLetters(new Character[]{'с', null, null, 'и', null});
        game.setMaybeLetters(new Character[]{'т', 'с', 'и'});
        game.setSkipLetters(new Character[]{'у', 'ш', 'й', 'ы', 'ь', 'п'});
        assertNotNull(game.guessWord());
    }
}
