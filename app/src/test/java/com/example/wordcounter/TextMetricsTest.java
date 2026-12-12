package com.example.wordcounter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TextMetricsTest {
    @Test
    public void countsBothExamplesFromTheBrief() {
        assertCounts("Good morning", 2, 1, 0, 0, 11);
        assertCounts("The war started on September 1. Sad.", 7, 2, 2, 1, 27);
    }

    @Test
    public void emptySeparatorsControlsAndInvisibleFormattingAreBlank() {
        assertTrue(TextMetrics.isBlank(""));
        assertTrue(TextMetrics.isBlank(" \t\n\u00A0\u200B\uFEFF"));
        assertFalse(TextMetrics.isBlank("\u200B0 "));
        assertFalse(TextMetrics.isBlank("!"));
        assertCounts("", 0, 0, 0, 0, 0);
    }

    @Test
    public void numbersSplitFromLettersButKeepOneDecimalSeparator() {
        assertCounts("abc123 12.5 0,75.", 4, 1, 3, 3, 3);
        assertCounts("123", 1, 1, 0, 1, 0);
    }

    @Test
    public void apostrophesAndHyphensJoinWordsAndCountAsPunctuation() {
        assertCounts("it's second-hand", 2, 1, 2, 0, 13);
        assertCounts("It’s non‑stop", 2, 1, 2, 0, 10);
    }

    @Test
    public void lithuanianLettersAndCombiningMarksStayInTheWord() {
        assertCounts("Ąžuolas, gėlė!", 2, 1, 2, 0, 11);
        // The dots in this spelling of gėlė are separate combining marks.
        assertCounts("ge\u0307le\u0307", 1, 1, 0, 0, 4);
    }

    @Test
    public void punctuationAloneCannotStartASentence() {
        assertCounts("?! …", 0, 0, 3, 0, 0);
    }

    @Test
    public void repeatedEndingsFinishOneSentenceAndNewlinesDoNotSplitIt() {
        assertCounts("Ready?!\nGo\nnow… Done", 4, 3, 3, 0, 14);
        assertCounts("A… B。 C！ D？", 4, 4, 4, 0, 4);
    }

    private static void assertCounts(String text, int words, int sentences,
                                     int punctuation, int numbers, int letters) {
        TextMetrics result = TextMetrics.count(text);
        assertEquals(text + " words", words, result.words);
        assertEquals(text + " sentences", sentences, result.sentences);
        assertEquals(text + " punctuation", punctuation, result.punctuation);
        assertEquals(text + " numbers", numbers, result.numbers);
        assertEquals(text + " letters", letters, result.letters);
    }
}
