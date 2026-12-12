package com.example.wordcounter;

import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

/** In-memory session data, retained across screen rotations. */
public class CounterViewModel extends ViewModel {
    static final class Entry {
        final String text;
        final TextMetrics metrics;

        Entry(String text) {
            this.text = text;
            metrics = TextMetrics.count(text);
        }
    }

    final List<Entry> history = new ArrayList<>();
    Entry displayed;
    String generatedSample;
    int nextSample;

    void calculate(String text) {
        displayed = new Entry(text);
        history.add(displayed);
    }
}
