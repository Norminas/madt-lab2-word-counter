package com.example.wordcounter;

import static android.content.DialogInterface.BUTTON_NEGATIVE;
import static android.content.DialogInterface.BUTTON_POSITIVE;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.robolectric.Shadows.shadowOf;

import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.android.controller.ActivityController;
import org.robolectric.annotation.Config;
import org.robolectric.shadows.ShadowDialog;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, qualifiers = "en-rUS")
public class MainActivityTest {
    private ActivityController<MainActivity> controller;
    private View screen;
    private EditText input;
    private ViewGroup history;

    @Before
    public void openCounter() {
        controller = Robolectric.buildActivity(MainActivity.class).setup();
        bindViews();
    }

    private void bindViews() {
        screen = controller.get().findViewById(R.id.screen);
        input = screen.findViewById(R.id.input);
        history = screen.findViewById(R.id.history_list);
    }

    @After
    public void closeCounter() {
        controller.close();
    }

    @Test
    public void blankInputShowsAnErrorAndEditingHidesIt() {
        View error = screen.findViewById(R.id.error);
        assertEquals(View.GONE, screen.findViewById(R.id.clear).getVisibility());
        click(R.id.count);
        assertEquals(View.VISIBLE, error.getVisibility());

        input.setText(" \n\u00A0\u200B");
        assertEquals(View.GONE, error.getVisibility());
        click(R.id.count);
        assertEquals(View.VISIBLE, error.getVisibility());
        assertHistorySize(0);
        assertNoResults();

        click(R.id.clear);
        assertEquals("", input.getText().toString());
        assertEquals(View.GONE, error.getVisibility());
    }

    @Test
    public void bothBriefExamplesShowTheirCountsAndNewestHistoryFirst() {
        click(R.id.generate);
        assertEquals("Good morning", input.getText().toString());
        click(R.id.count);
        assertResults("2", "1", "0", "0", "11");
        assertHistorySize(1);

        click(R.id.generate);
        assertEquals("The war started on September 1. Sad.", input.getText().toString());
        assertNoResults();
        click(R.id.count);
        assertResults("7", "2", "2", "1", "27");
        assertHistorySize(2);
        View newest = history.getChildAt(0);
        assertEquals(input.getText().toString(), text(newest, R.id.entry_text));
        assertEquals("Words 7 · Sentences 2 · Punctuation 2\nNumbers 1 · Letters 27",
                text(newest, R.id.entry_counts));
        assertEquals("Good morning", text(history.getChildAt(1), R.id.entry_text));
    }

    @Test
    public void clearingAnEditedCountRequiresConsentAndKeepsHistory() {
        input.setText("First");
        click(R.id.count);
        input.append(" draft");
        assertNoResults();
        assertEquals(View.VISIBLE, screen.findViewById(R.id.clear).getVisibility());

        click(R.id.clear);
        chooseDraftAction(BUTTON_NEGATIVE);
        assertEquals("First draft", input.getText().toString());
        click(R.id.clear);
        chooseDraftAction(BUTTON_POSITIVE);
        assertEquals("", input.getText().toString());
        assertEquals(View.GONE, screen.findViewById(R.id.clear).getVisibility());
        assertHistorySize(1);
        assertEquals("First", text(history.getChildAt(0), R.id.entry_text));
    }

    @Test
    public void generateReplacesUntouchedSamplesButProtectsEditedOnes() {
        click(R.id.generate);
        click(R.id.generate);
        assertEquals("The war started on September 1. Sad.", input.getText().toString());
        input.append(" Extra");

        click(R.id.generate);
        chooseDraftAction(BUTTON_POSITIVE);
        // The third sample uses a random departure hour from 11 through 19.
        assertTrue(input.getText().toString().matches("Our train leaves at 1[1-9]\\. Ready to go\\?"));
        assertEquals(input.length(), input.getSelectionStart());
        assertHistorySize(0);
    }

    @Test
    public void historyRestoresTheSavedTextAndCountsAfterDiscardingADraft() {
        input.setText("Tea 2?");
        click(R.id.count);
        input.setText("Uncounted draft");
        history.getChildAt(0).performClick();
        chooseDraftAction(BUTTON_POSITIVE);

        assertEquals("Tea 2?", input.getText().toString());
        assertResults("2", "1", "1", "1", "3");
        assertHistorySize(1);
    }

    @Test
    public void recreationKeepsResultsAndAccessibleHistoryRestoresAnOlderCount() {
        input.setText("First");
        click(R.id.count);
        input.setText("Tea 2?");
        click(R.id.count);
        controller.recreate();
        bindViews();

        assertEquals("Tea 2?", input.getText().toString());
        assertResults("2", "1", "1", "1", "3");
        assertHistorySize(2);
        View older = history.getChildAt(1);
        assertTrue(older.performAccessibilityAction(AccessibilityNodeInfo.ACTION_CLICK, null));
        shadowOf(Looper.getMainLooper()).idle();

        assertEquals("First", input.getText().toString());
        assertResults("1", "1", "0", "0", "5");
        assertHistorySize(2);
    }

    @Test
    public void screenUsesTheLargerOfSystemBarAndKeyboardInsets() {
        WindowInsetsCompat insets = new WindowInsetsCompat.Builder()
                .setInsets(WindowInsetsCompat.Type.systemBars(), Insets.of(0, 24, 0, 48))
                .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, 240))
                .build();
        ViewCompat.dispatchApplyWindowInsets(screen, insets);

        assertEquals(24, screen.getPaddingTop());
        assertEquals(240, screen.getPaddingBottom());
    }

    private void click(int id) {
        screen.findViewById(id).performClick();
    }

    private void chooseDraftAction(int button) {
        AlertDialog dialog = (AlertDialog) ShadowDialog.getLatestDialog();
        assertNotNull(dialog);
        assertTrue(dialog.isShowing());
        dialog.getButton(button).performClick();
        // Dialog button callbacks and the history scroll are posted to the main queue.
        shadowOf(Looper.getMainLooper()).idle();
        assertFalse(dialog.isShowing());
    }

    private static String text(View parent, int id) {
        TextView label = parent.findViewById(id);
        return label.getText().toString();
    }

    private void assertHistorySize(int size) {
        assertEquals(size, history.getChildCount());
        assertEquals(String.valueOf(size), text(screen, R.id.history_count));
        assertEquals(size == 0 ? View.VISIBLE : View.GONE,
                screen.findViewById(R.id.history_empty).getVisibility());
    }

    private void assertNoResults() {
        String dash = controller.get().getString(R.string.no_result);
        assertResults(dash, dash, dash, dash, dash);
    }

    private void assertResults(String words, String sentences, String punctuation,
                               String numbers, String letters) {
        assertEquals(words, text(screen, R.id.words));
        assertEquals(sentences, text(screen, R.id.sentences));
        assertEquals(punctuation, text(screen, R.id.punctuation));
        assertEquals(numbers, text(screen, R.id.numbers));
        assertEquals(letters, text(screen, R.id.letters));
    }
}
