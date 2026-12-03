package ro.so.android.numeprenume;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

// Laboratorul 9: test instrumentat cu Espresso.
// Ruleaza pe emulator sau telefon, pentru ca apasa un buton real din interfata.
@RunWith(AndroidJUnit4.class)
public class MainActivityTest {

    // Inainte de fiecare test porneste meniul (MainActivity).
    @Rule
    public ActivityScenarioRule<MainActivity> rule =
            new ActivityScenarioRule<>(MainActivity.class);

    @Test
    public void startButton_opensGameBoard() {
        // Act: apasam butonul Start joc.
        onView(withId(R.id.buttonStart)).perform(click());

        // Assert: tabla jocului este pe ecran.
        onView(withId(R.id.boardView)).check(matches(isDisplayed()));
    }
}
