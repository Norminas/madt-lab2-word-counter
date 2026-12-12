package com.example.wordcounter;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.Visibility.GONE;
import static androidx.test.espresso.matcher.ViewMatchers.hasChildCount;
import static androidx.test.espresso.matcher.ViewMatchers.hasDescendant;
import static androidx.test.espresso.matcher.ViewMatchers.isCompletelyDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isDescendantOfA;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withParent;
import static androidx.test.espresso.matcher.ViewMatchers.withParentIndex;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.Matchers.allOf;

import android.content.Context;
import android.graphics.Rect;
import android.view.View;
import android.widget.ScrollView;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.ViewInteraction;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.hamcrest.Matcher;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class WordCounterUiTest {
    @Rule
    public final ActivityScenarioRule<MainActivity> activityRule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void countShowsAllFiveResultsAndSavesTheSummary() {
        enterText("Good morning");
        tap(R.id.count);

        onView(withId(R.id.results)).perform(scrollTo()).check(matches(isDisplayed()));
        onView(withId(R.id.words)).check(matches(isDisplayed()));
        onView(withId(R.id.sentences)).check(matches(isDisplayed()));
        onView(withId(R.id.punctuation)).check(matches(isDisplayed()));
        onView(withId(R.id.numbers)).check(matches(isDisplayed()));
        onView(withId(R.id.letters)).check(matches(isDisplayed()));
        checkResults(2, 1, 0, 0, 11);
        checkHistorySize(1);
        onView(withId(R.id.history_empty)).check(matches(withEffectiveVisibility(GONE)));
        Context context = ApplicationProvider.getApplicationContext();
        String summary = context.getString(R.string.history_summary, 2, 1, 0, 0, 11);
        checkHistoryRow(0, "Good morning")
                .check(matches(hasDescendant(allOf(withId(R.id.entry_counts), withText(summary)))));
    }

    @Test
    public void blankInputShowsAnErrorAndPreservesHistory() {
        enterText("Keep me");
        tap(R.id.count);
        enterText(" \t\n\u200B");
        tap(R.id.count);

        onView(withId(R.id.error)).perform(scrollTo())
                .check(matches(allOf(isDisplayed(), withText(R.string.empty_input))));
        checkNoResults();
        checkHistorySize(1);
        checkHistoryRow(0, "Keep me");

        enterText("New text");
        onView(withId(R.id.error)).check(matches(withEffectiveVisibility(GONE)));
    }

    @Test
    public void editingResetsResultsAndRecountingAddsTheNewestEntryFirst() {
        enterText("One");
        tap(R.id.count);
        checkResults(1, 1, 0, 0, 3);

        enterText("Ready?! Pay 12.50, get 2.");
        checkNoResults();
        checkHistorySize(1);
        tap(R.id.count);

        // The decimal point counts as punctuation but does not end a sentence.
        checkResults(5, 2, 5, 2, 11);
        checkHistorySize(2);
        checkHistoryRow(0, "Ready?! Pay 12.50, get 2.");
        checkHistoryRow(1, "One");
    }

    @Test
    public void generateReplacesAnUneditedSampleAndOnlyCountSavesIt() {
        Context context = ApplicationProvider.getApplicationContext();
        // The first two samples have no random number placeholder in either language.
        String[] samples = context.getResources().getStringArray(R.array.samples);
        tap(R.id.generate);
        onView(withId(R.id.input)).check(matches(withText(samples[0])));
        tap(R.id.generate);
        onView(withId(R.id.input)).check(matches(withText(samples[1])));
        checkNoResults();
        checkHistorySize(0);

        tap(R.id.count);
        onView(withId(R.id.sentences)).check(matches(withText("2")));
        onView(withId(R.id.numbers)).check(matches(withText("1")));
        checkHistorySize(1);
        checkHistoryRow(0, samples[1]);
    }

    @Test
    public void cancelKeepsTheDraftAndDiscardClearsIt() {
        enterText("Unfinished draft");
        tap(R.id.clear);
        onView(withText(R.string.discard_title)).inRoot(isDialog()).check(matches(isDisplayed()));
        onView(allOf(withId(android.R.id.button2), withText(android.R.string.cancel)))
                .inRoot(isDialog()).perform(click());
        onView(withId(R.id.input)).check(matches(withText("Unfinished draft")));

        tap(R.id.clear);
        onView(allOf(withId(android.R.id.button1), withText(R.string.discard)))
                .inRoot(isDialog()).perform(click());
        onView(withId(R.id.input)).check(matches(withText("")));
        onView(withId(R.id.clear)).check(matches(withEffectiveVisibility(GONE)));
        checkHistorySize(0);
    }

    @Test
    public void tappingAnOlderEntryRestoresItsTextAndResultsWithoutAddingACopy() {
        enterText("First one.");
        tap(R.id.count);
        enterText("3!");
        tap(R.id.count);
        checkResults(1, 1, 1, 1, 0);

        checkHistoryRow(1, "First one.").perform(click());
        onView(withId(R.id.input)).check(matches(withText("First one.")));
        checkResults(2, 1, 1, 0, 8);
        checkHistorySize(2);
    }

    @Test
    public void recreationKeepsTheInputResultsAndHistory() {
        enterText("Hello, 42!");
        tap(R.id.count);
        activityRule.getScenario().recreate();

        onView(withId(R.id.input)).check(matches(withText("Hello, 42!")));
        checkResults(2, 1, 2, 1, 5);
        checkHistorySize(1);
        checkHistoryRow(0, "Hello, 42!");
    }

    private static void enterText(String text) {
        onView(withId(R.id.input)).perform(scrollTo(), replaceText(text), closeSoftKeyboard());
    }

    private static void tap(int id) {
        onView(withId(id)).perform(scrollTo(), click());
    }

    private static void checkResults(int words, int sentences, int punctuation, int numbers, int letters) {
        onView(withId(R.id.words)).check(matches(withText(String.valueOf(words))));
        onView(withId(R.id.sentences)).check(matches(withText(String.valueOf(sentences))));
        onView(withId(R.id.punctuation)).check(matches(withText(String.valueOf(punctuation))));
        onView(withId(R.id.numbers)).check(matches(withText(String.valueOf(numbers))));
        onView(withId(R.id.letters)).check(matches(withText(String.valueOf(letters))));
    }

    private static void checkNoResults() {
        int[] ids = {R.id.words, R.id.sentences, R.id.punctuation, R.id.numbers, R.id.letters};
        for (int id : ids) {
            onView(withId(id)).check(matches(withText(R.string.no_result)));
        }
    }

    private static void checkHistorySize(int size) {
        onView(withId(R.id.history_count)).check(matches(withText(String.valueOf(size))));
        onView(withId(R.id.history_list)).check(matches(hasChildCount(size)));
    }

    // Each row has the same child IDs. Match its position and text before checking or tapping it.
    private static ViewInteraction checkHistoryRow(int index, String text) {
        return onView(allOf(withParent(withId(R.id.history_list)), withParentIndex(index),
                hasDescendant(allOf(withId(R.id.entry_text), withText(text)))))
                .perform(scrollToHistoryRow())
                .check(matches(isCompletelyDisplayed()));
    }

    private static ViewAction scrollToHistoryRow() {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() {
                return isDescendantOfA(withId(R.id.screen));
            }

            @Override
            public String getDescription() {
                return "scroll the history row into the visible area between the system bars";
            }

            @Override
            public void perform(UiController uiController, View row) {
                ScrollView screen = row.getRootView().findViewById(R.id.screen);
                Rect bounds = new Rect();
                row.getDrawingRect(bounds);
                screen.offsetDescendantRectToMyCoords(row, bounds);

                // Aim for the center between the insets. ScrollView stops at the content edges.
                int top = screen.getPaddingTop();
                int bottom = screen.getHeight() - screen.getPaddingBottom();
                screen.scrollTo(0, bounds.centerY() - (top + bottom) / 2);
                uiController.loopMainThreadUntilIdle();
            }
        };
    }
}
