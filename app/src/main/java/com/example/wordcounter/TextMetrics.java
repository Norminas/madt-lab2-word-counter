package com.example.wordcounter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Counts text without depending on Android views or resources. */
public final class TextMetrics {
    // Pasted text may contain only separators, controls or invisible formatting characters.
    private static final Pattern BLANK = Pattern.compile("[\\p{Z}\\p{Cc}\\p{Cf}]*");
    private static final Pattern PUNCTUATION = Pattern.compile("\\p{P}");
    private static final Pattern LETTER = Pattern.compile("\\p{L}");

    // Match whole numbers (including decimals) before looking for sentence endings.
    // Groups 1, 2 and 3 identify a number, a word and a sentence ending respectively.
    private static final Pattern TOKEN = Pattern.compile(
            "(\\p{Nd}+(?:[.,]\\p{Nd}+)?)"
            + "|(\\p{L}[\\p{L}\\p{M}]*(?:['’‐‑-]\\p{L}[\\p{L}\\p{M}]*)*+)"
            + "|([.!?…。！？]+)");

    public final int sentences;
    public final int words;
    public final int punctuation;
    public final int numbers;
    public final int letters;

    private TextMetrics(int sentences, int words, int punctuation, int numbers, int letters) {
        this.sentences = sentences;
        this.words = words;
        this.punctuation = punctuation;
        this.numbers = numbers;
        this.letters = letters;
    }

    public static boolean isBlank(String text) {
        return BLANK.matcher(text).matches();
    }

    public static TextMetrics count(String text) {
        int sentences = 0;
        int words = 0;
        int numbers = 0;
        boolean inSentence = false;
        Matcher tokens = TOKEN.matcher(text);
        while (tokens.find()) {
            if (tokens.start(3) != -1) {
                if (inSentence) {
                    sentences++;
                    inSentence = false;
                }
            } else {
                words++;
                if (tokens.start(1) != -1) {
                    numbers++;
                }
                inSentence = true;
            }
        }
        // An unfinished sentence still counts, for example "Good morning".
        if (inSentence) {
            sentences++;
        }
        return new TextMetrics(sentences, words, matches(PUNCTUATION, text),
                numbers, matches(LETTER, text));
    }

    private static int matches(Pattern pattern, String text) {
        int total = 0;
        Matcher matcher = pattern.matcher(text);
        while (matcher.find()) {
            total++;
        }
        return total;
    }
}
