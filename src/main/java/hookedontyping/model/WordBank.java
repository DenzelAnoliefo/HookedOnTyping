package hookedontyping.model;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * The words that go on fish (FR 6). A word isn't used twice in a stage until
 * every other word of that length range has been used.
 * Written with help from Claude Code.
 *
 * @author Denzel
 */
public class WordBank {
    private final List<String> words;
    private final Set<String> used = new HashSet<>();
    private final Random random;

    /**
     * Makes a word bank from a list (tests use this one).
     *
     * @param words  the words and phrases
     * @param random where the randomness comes from
     */
    public WordBank(List<String> words, Random random) {
        this.words = List.copyOf(words);
        this.random = random;
    }

    /**
     * Loads a word bank from a file in src/main/resources. One word or phrase per line.
     * Blank lines and lines starting with # are skipped.
     *
     * @param fileName the file's name, for example "words.txt"
     * @param random   where the randomness comes from
     * @return the loaded word bank
     * @throws IOException if the file is missing (the message names the file)
     */
    public static WordBank load(String fileName, Random random) throws IOException {
        InputStream in = WordBank.class.getResourceAsStream("/" + fileName);
        if (in == null) {
            throw new IOException("Could not load the word list: " + fileName);
        }
        List<String> words = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim().toLowerCase();
                if (!line.isEmpty() && !line.startsWith("#")) {
                    words.add(line);
                }
            }
        }
        return new WordBank(words, random);
    }

    /** Lets every word be used again. Game calls this at the start of every stage (FR 6). */
    public void resetForNewStage() {
        used.clear();
    }

    /**
     * Picks a word that hasn't been used this stage. If every word of that length
     * range has been used, those words are reshuffled and can be used again.
     *
     * @param minLength shortest allowed length
     * @param maxLength longest allowed length
     * @return a word or phrase between those lengths
     */
    public String nextWord(int minLength, int maxLength) {
        List<String> inRange = new ArrayList<>();
        List<String> unused = new ArrayList<>();
        for (String word : words) {
            if (word.length() >= minLength && word.length() <= maxLength) {
                inRange.add(word);
                if (!used.contains(word)) {
                    unused.add(word);
                }
            }
        }
        if (inRange.isEmpty()) {
            throw new IllegalStateException("No words available for this length range.");
        }
        if (unused.isEmpty()) {
            used.removeAll(inRange);
            unused = inRange;
        }
        String word = unused.get(random.nextInt(unused.size()));
        used.add(word);
        return word;
    }
}
