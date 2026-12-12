package com.example.wordcounter;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.accessibility.AccessibilityNodeInfoCompat.AccessibilityActionCompat;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.concurrent.ThreadLocalRandom;

public class MainActivity extends AppCompatActivity {
    private CounterViewModel session;
    private ScrollView screen;
    private EditText input;
    private LinearLayout history;
    private TextView error;
    private View clear;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        session = new ViewModelProvider(this).get(CounterViewModel.class);
        screen = findViewById(R.id.screen);
        input = findViewById(R.id.input);
        history = findViewById(R.id.history_list);
        error = findViewById(R.id.error);
        clear = findViewById(R.id.clear);

        WindowCompat.getInsetsController(getWindow(), screen)
                .setAppearanceLightStatusBars(MaterialColors.isColorLight(getColor(R.color.page)));
        ViewCompat.setOnApplyWindowInsetsListener(screen, (view, insets) -> {
            int types = WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime()
                    | WindowInsetsCompat.Type.displayCutout();
            Insets edges = insets.getInsets(types);
            view.setPadding(edges.left, edges.top, edges.right, edges.bottom);
            return insets;
        });

        clear.setOnClickListener(v -> confirmIfDraft(() -> input.setText("")));
        findViewById(R.id.generate).setOnClickListener(v -> confirmIfDraft(this::generateSample));
        findViewById(R.id.count).setOnClickListener(v -> countInput());
        input.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable text) {
                error.setVisibility(View.GONE);
                clear.setVisibility(text.length() == 0 ? View.GONE : View.VISIBLE);
                // Once the user edits a sample, protect it like any other draft.
                if (session.generatedSample != null && !session.generatedSample.contentEquals(text)) {
                    session.generatedSample = null;
                }
                // Restoring the same text after a rotation must keep its result.
                if (session.displayed != null && !session.displayed.text.contentEquals(text)) {
                    session.displayed = null;
                    showResult();
                }
            }
        });

        for (CounterViewModel.Entry entry : session.history) {
            addHistoryRow(entry);
        }
        showHistorySize();
        showResult();
    }

    private void confirmIfDraft(Runnable action) {
        if (session.displayed != null || session.generatedSample != null
                || TextMetrics.isBlank(input.getText().toString())) {
            action.run();
            return;
        }
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.discard_title)
                .setMessage(R.string.discard_message)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.discard, (dialog, which) -> action.run())
                .show();
    }

    private void generateSample() {
        String[] samples = getResources().getStringArray(R.array.samples);
        String template = samples[session.nextSample];
        session.nextSample = (session.nextSample + 1) % samples.length;
        int number = ThreadLocalRandom.current().nextInt(11, 20);
        session.generatedSample = String.format(getResources().getConfiguration().getLocales().get(0),
                template, number);
        input.setText(session.generatedSample);
        input.setSelection(input.length());
    }

    private void countInput() {
        String text = input.getText().toString();
        if (TextMetrics.isBlank(text)) {
            error.setVisibility(View.VISIBLE);
            return;
        }
        WindowCompat.getInsetsController(getWindow(), screen).hide(WindowInsetsCompat.Type.ime());
        input.clearFocus();
        session.calculate(text);
        showResult();
        addHistoryRow(session.displayed);
        showHistorySize();
    }

    private void showResult() {
        TextMetrics result = session.displayed == null ? null : session.displayed.metrics;
        setValue(R.id.words, result == null ? null : result.words);
        setValue(R.id.sentences, result == null ? null : result.sentences);
        setValue(R.id.punctuation, result == null ? null : result.punctuation);
        setValue(R.id.numbers, result == null ? null : result.numbers);
        setValue(R.id.letters, result == null ? null : result.letters);
    }

    private void setValue(int id, Integer value) {
        TextView label = findViewById(id);
        label.setText(value == null ? getString(R.string.no_result) : value.toString());
    }

    private void showHistorySize() {
        setValue(R.id.history_count, session.history.size());
        findViewById(R.id.history_empty).setVisibility(
                session.history.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void addHistoryRow(CounterViewModel.Entry entry) {
        View row = getLayoutInflater().inflate(R.layout.history_entry, history, false);
        TextView text = row.findViewById(R.id.entry_text);
        TextView counts = row.findViewById(R.id.entry_counts);
        text.setText(entry.text);
        TextMetrics m = entry.metrics;
        counts.setText(getString(R.string.history_summary,
                m.words, m.sentences, m.punctuation, m.numbers, m.letters));
        row.setOnClickListener(v -> confirmIfDraft(() -> restoreEntry(entry)));
        ViewCompat.replaceAccessibilityAction(row, AccessibilityActionCompat.ACTION_CLICK,
                getString(R.string.restore_entry), (view, args) -> view.performClick());
        history.addView(row, 0);
    }

    private void restoreEntry(CounterViewModel.Entry entry) {
        session.displayed = entry;
        input.setText(entry.text);
        showResult();
        screen.post(() -> screen.smoothScrollTo(0, 0));
    }
}
