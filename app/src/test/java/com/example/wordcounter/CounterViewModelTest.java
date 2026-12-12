package com.example.wordcounter;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CounterViewModelTest {
    @Test
    public void newSessionStartsEmptyAtTheFirstSample() {
        CounterViewModel session = new CounterViewModel();

        assertTrue(session.history.isEmpty());
        assertNull(session.displayed);
        assertNull(session.generatedSample);
        assertEquals(0, session.nextSample);
    }

    @Test
    public void entryKeepsTheOriginalTextAndItsCounts() {
        CounterViewModel.Entry entry = new CounterViewModel.Entry("  Tea 2?\n");

        assertEquals("  Tea 2?\n", entry.text);
        assertEquals(2, entry.metrics.words);
        assertEquals(1, entry.metrics.sentences);
        assertEquals(1, entry.metrics.punctuation);
        assertEquals(1, entry.metrics.numbers);
        assertEquals(3, entry.metrics.letters);
    }

    @Test
    public void calculateDisplaysTheNewestEntryAndKeepsEarlierCounts() {
        CounterViewModel session = new CounterViewModel();
        session.calculate("First");
        CounterViewModel.Entry first = session.displayed;

        session.calculate("Tea 2?");

        assertEquals(2, session.history.size());
        assertSame(first, session.history.get(0));
        assertEquals("First", first.text);
        assertEquals(1, first.metrics.words);
        assertSame(session.displayed, session.history.get(1));
        assertEquals("Tea 2?", session.displayed.text);
        assertEquals(2, session.displayed.metrics.words);
    }
}
