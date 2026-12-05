package com.example.ukuniversities.ui;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility;
import static androidx.test.espresso.matcher.ViewMatchers.Visibility;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import com.example.ukuniversities.R;
import com.example.ukuniversities.ui.list.ListActivity;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public final class ListScreenTest {
    @Rule
    public final ActivityScenarioRule<ListActivity> activityRule = new ActivityScenarioRule<>(ListActivity.class);

    @Test
    public void showsDirectoryHeaderAndSearchField() {
        onView(withText("UK Universities")).check(matches(isDisplayed()));
        onView(withId(R.id.searchInput)).check(matches(isDisplayed()));
        onView(withId(R.id.universityList)).check(matches(isDisplayed()));
        onView(withId(R.id.alphaChart)).check(matches(isDisplayed()));
        onView(withId(R.id.countValue)).check(matches(isDisplayed()));
        onView(withId(R.id.resultsLabel)).check(matches(isDisplayed()));
    }

    @Test
    public void emptySearchCanBeClearedFromTheEmptyState() {
        onView(withId(R.id.searchInput)).perform(replaceText("zzzxq-not-found"));
        onView(withId(R.id.emptyState)).check(matches(isDisplayed()));
        onView(withId(R.id.emptyClearSearch)).check(matches(isDisplayed())).perform(click());
        onView(withId(R.id.searchInput)).check(matches(withText("")));
        onView(withId(R.id.emptyClearSearch)).check(matches(withEffectiveVisibility(Visibility.GONE)));
    }
}
