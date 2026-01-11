package ru.yandex.practicum.app;

import static ru.yandex.practicum.service.WordleGame.MAX_STEPS;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import ru.yandex.practicum.exceptions.WordleGameNoSuggestionsFoundException;
import ru.yandex.practicum.model.WordleDictionary;
import ru.yandex.practicum.loader.WordleDictionaryLoader;
import ru.yandex.practicum.service.WordleGame;
import ru.yandex.practicum.model.WordleServerStatistic;
import ru.yandex.practicum.model.WordleServerStatistic.WordleServerStatisticItem;
import ru.yandex.practicum.exceptions.WordleGameException;
import ru.yandex.practicum.service.WordleServerClientResult;
import ru.yandex.practicum.service.http.WordleServerClient;

public class Wordle {

    public static final String WORDS_FILE = "words_ru.txt";

    public static final String SERVER_ADDR = "localhost";

    public static final int SERVER_PORT = 8080;

    private final PrintWriter log;

    Wordle(PrintWriter log) {
        this.log = log;
    }

    public static void main(String[] args) {
        try (FileOutputStream fos = new FileOutputStream("log.txt"); Writer writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
            PrintWriter log = new PrintWriter(writer, true);
            try {
                WordleDictionary wordleDictionary = new WordleDictionaryLoader(log).loadDictionaryFromFile(WORDS_FILE);
                WordleGame wordleGame = new WordleGame(log, wordleDictionary);
                new Wordle(log).playGame(wordleGame);
            } catch (Exception e) {
                e.printStackTrace(log);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void playGame(WordleGame wordleGame) throws WordleGameException, IOException, InterruptedException {
        log.println("начало игры");
        Scanner scanner = new Scanner(System.in);
        wordleGame.reset();
        wordleGame.setGuessWords();
        String lastCandidate = "";
        int usedGuess = 0;
        System.out.println("Угадайте слово из пяти букв, у вас шесть попыток \nEnter - ввод слова или подсказка");
        while (!wordleGame.isEnd()) {
            log.println("ждём ввода слова");
            String candidate = scanner.nextLine();

            if (candidate.isBlank()) {
                String guess = "";
                try {
                    guess = wordleGame.guessWord();
                } catch (WordleGameNoSuggestionsFoundException e) {
                    log.println(e);
                }

                log.println("пользователь воспользовался подсказкой: " + guess);
                usedGuess++;
                candidate = guess;
                System.out.println(candidate);
            } else {
                log.println("пользователь ввёл слово: " + candidate);
            }

            String resume;
            try {
                resume = wordleGame.checkWord(candidate);
                String state = wordleGame.getState();
                log.println("результат проверки слова получен");
                System.out.println(resume + " " + state);
                lastCandidate = candidate;
            } catch (WordleGameException e) {
                System.out.println(e.getMessage());
                log.println("ошибка при проверке слова");
                e.printStackTrace(log);
            }
        }
        System.out.println("Правильный ответ: " + wordleGame.getAnswer());
        log.println("Игра окончена");
        if(lastCandidate.equalsIgnoreCase(wordleGame.getAnswer())) {
            System.out.println("Поздравляем с победой!");
            System.out.println("Если хотите опубликовать результат, введите свой никнейм:");
            String username = scanner.nextLine();
            if(username.isBlank()) {
                return;
            }
            sendResult(new WordleServerClientResult(username, MAX_STEPS + wordleGame.getSteps(), usedGuess > 0, true));
        }

    }

    private void sendResult(WordleServerClientResult result) throws IOException, InterruptedException {
        WordleServerClient wordleClient = new WordleServerClient(log, SERVER_ADDR, SERVER_PORT);
        wordleClient.sendResult(result);
        WordleServerStatistic statistic = wordleClient.getStatistic(result.getUsername());
        System.out.println("Статистика побед:");
        for (WordleServerStatisticItem item: statistic.getRating()) {
            System.out.printf("%d. %s:\t%d\n", item.getRate(), item.getUsername(), item.getCountWin());
        }
    }

}
