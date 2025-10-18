package ru.yandex.practicum;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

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
            //log = new PrintWriter(System.out, true);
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
        String lastResume = "";
        String lastCandidate = "";
        int usedGuess = 0;
        System.out.println("Угадайте слово из пяти букв, у вас шесть попыток \nEnter - ввод слова или подсказка");
        while (!wordleGame.isEnd()) {
            log.println("ждём ввода слова");
            String candidate = scanner.nextLine();
            String guess = wordleGame.guessWord(lastCandidate, lastResume);
            if (candidate.isBlank()) {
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
                lastResume = resume;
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
            sendResult(new WordleServerClientResult(username));
        }

    }

    private void sendResult(WordleServerClientResult result) throws IOException, InterruptedException {
        WordleServerClient wordleClient = new WordleServerClient(log, SERVER_ADDR, SERVER_PORT);
        wordleClient.sendResult(result);
        WordleServerStatistic statistic = wordleClient.getStatistic(result.getUsername());
        System.out.println("Статистика побед:");
        for (int pos = 0; pos < statistic.getRating().size(); pos++) {
            WordleServerStatistic.WordleServerStatisticItem item = statistic.getRating().get(pos);
            System.out.printf("%d. %s:\t%d\n", pos + statistic.getStart() + 1, item.getUsername(), item.getCount());
        }
    }

}
