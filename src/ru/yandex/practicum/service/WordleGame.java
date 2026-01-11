package ru.yandex.practicum.service;

import java.io.PrintWriter;
import java.util.*;
import ru.yandex.practicum.exceptions.WordleGameException;
import ru.yandex.practicum.exceptions.WordleGameNoSuchWordException;
import ru.yandex.practicum.exceptions.WordleGameNoSuggestionsFoundException;
import ru.yandex.practicum.exceptions.WordleGameWrongWordException;
import ru.yandex.practicum.exceptions.WordleGameWrongWordLengthException;
import ru.yandex.practicum.model.WordleDictionary;

public class WordleGame {
    public static final int WORD_LENGTH = 5;
    public static final int MAX_STEPS = 6;
    private final WordleDictionary wholeDictionary = new WordleDictionary();
    private final WordleDictionary gameDictionary = new WordleDictionary();
    private final PrintWriter log;
    private final Set<Character> skipLetters = new HashSet<>();
    private final Set<Character> maybeLetters = new HashSet<>();
    private final List<Character> okLetters = new ArrayList<>();
    private List<String> guessWord = new ArrayList<>(gameDictionary.getAll());
    private String answer;
    private int steps = -1;
    private final Random random = new Random();

    public WordleGame(PrintWriter log, WordleDictionary someDictionary) throws WordleGameWrongWordException {
        this.log = log;
        initDictionaryFrom(someDictionary);
        wholeDictionary.addAll(gameDictionary.getAll());
        log.println(String.format("В словарь игры загружено %d слов", wholeDictionary.size()));
    }

    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) throws WordleGameNoSuchWordException {
        if (gameDictionary.isEmpty() || !gameDictionary.contains(answer)) {
            throw new WordleGameNoSuchWordException(answer);
        }
        this.answer = answer;
    }

    private void initDictionaryFrom(WordleDictionary someDictionary) throws WordleGameWrongWordException {
        for (String word : someDictionary.getAll()) {
            addWord(word);
        }
    }

    public void addWord(String rawWord) throws WordleGameWrongWordException {
        String word = WordleDictionary.normalizeWord(rawWord);
        if (!word.isBlank() && word.length() == WORD_LENGTH) {
            gameDictionary.add(word);
        }
    }

    public boolean isEnd() {
        return steps <= 0;
    }

    public void reset() {
        steps = MAX_STEPS;
        skipLetters.clear();
        maybeLetters.clear();
        okLetters.clear();
        okLetters.addAll(Arrays.asList(new Character[WORD_LENGTH]));

        answer = gameDictionary.getRandomWord();
    }

    private void validateWord(String candidate) throws WordleGameException {
        if (candidate == null || candidate.isBlank() || candidate.contains(" ")) {
            throw new WordleGameWrongWordException(candidate);
        }
        if (candidate.length() != WORD_LENGTH) {
            throw new WordleGameWrongWordLengthException(candidate);
        }
        if (!wholeDictionary.contains(candidate)) {
            throw new WordleGameNoSuchWordException(candidate);
        }
    }

    private String makeResume(String candidate) {
        StringBuilder sb = new StringBuilder();
        for (int c = 0; c < candidate.length(); c++) {
            if (answer.charAt(c) == candidate.charAt(c)) {
                sb.append("+");
            } else if (answer.contains(String.valueOf(candidate.charAt(c)))) {
                sb.append("^");
            } else {
                sb.append("-");
            }
        }
        return sb.toString();
    }

    public String checkWord(String rawCandidate) throws WordleGameException {
        String candidate = WordleDictionary.normalizeWord(rawCandidate);
        validateWord(candidate);
        steps--;
        if (candidate.equalsIgnoreCase(answer)) {
            steps *= -1;
            return "+++++ " + " слово отгадано";
        }
        return makeResume(candidate);
    }

    public String getState() {
        return String.format("попыток %d/%d", Math.abs(steps), MAX_STEPS);
    }

    public String guessWord() throws WordleGameException {
        if (guessWord.isEmpty()) {
            throw new WordleGameNoSuggestionsFoundException("Нет подходящих слов");
        }
        int index = random.nextInt(guessWord.size());
        return guessWord.remove(index);
    }

    public void setGuessWords() {
        guessWord = filterWordsByLetters(gameDictionary.getAll(), answer);
    }

    public static List<String> filterWordsByLetters(List<String> wordList, String answer) {
        Map<Character, Integer> answerLetterCount = countLetters(answer.toLowerCase());

        List<String> result = new ArrayList<>();
        for (String word : wordList) {
            if (containsAllLetters(word.toLowerCase(), answerLetterCount)) {
                result.add(word);
            }
        }
        return result;
    }

    private static Map<Character, Integer> countLetters(String word) {
        Map<Character, Integer> letterCount = new HashMap<>();
        for (char c : word.toCharArray()) {
            letterCount.put(c, letterCount.getOrDefault(c, 0) + 1);
        }
        return letterCount;
    }

    private static boolean containsAllLetters(String word, Map<Character, Integer> targetCount) {
        Map<Character, Integer> wordCount = countLetters(word);

        for (Map.Entry<Character, Integer> entry : targetCount.entrySet()) {
            char letter = entry.getKey();
            int requiredCount = entry.getValue();


            // Если в слове нет такой буквы или её меньше, чем нужно — не подходит
            if (!wordCount.containsKey(letter) || wordCount.get(letter) < requiredCount) {
                return false;
            }
        }
        return true;
    }

    public void setOkLetters(Character[] characters) {
        for (int idx = 0; idx < characters.length; idx++) {
            okLetters.set(idx, characters[idx]);
        }
    }

    public void setMaybeLetters(Character[] chars) {
        maybeLetters.addAll(Arrays.asList(chars));
    }

    public void setSkipLetters(Character[] chars) {
        skipLetters.addAll(Arrays.asList(chars));
    }

    public int getSteps() {
        return steps;
    }
}
