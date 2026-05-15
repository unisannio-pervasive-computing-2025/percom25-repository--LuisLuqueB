package com.example.esame;

import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.*;


@RunWith(AndroidJUnit4.class)
public class UserFlowTest {

    @Rule
    public ActivityScenarioRule<RegisterActivity> activityRule =
            new ActivityScenarioRule<>(RegisterActivity.class);

    @Test
    public void testRegister_SpinnerSelection() {

        onView(withId(R.id.spinnerRuolo)).perform(click());
        onData(allOf(is(instanceOf(String.class)), is("Tutor"))).perform(click());
        onView(withId(R.id.spinnerRuolo)).check(matches(withSpinnerText(containsString("Tutor"))));
    }

    @Test
    public void testRegister_FormFillAndCheck() {
        // Compila il modulo
        onView(withId(R.id.etNome)).perform(typeText("Mario Rossi"), closeSoftKeyboard());
        onView(withId(R.id.etNickname)).perform(typeText("SuperMario"), closeSoftKeyboard());
        onView(withId(R.id.etAzienda)).perform(typeText("Nintendo"), closeSoftKeyboard());

        // Verifica che i testi siano stati inseriti correttamente prima di cliccare
        onView(withId(R.id.etNickname)).check(matches(withText("SuperMario")));
        onView(withId(R.id.etAzienda)).check(matches(withText("Nintendo")));
    }

    @Test
    public void testRegisterLayoutIsCorrect() {
        // simula il click dal login alla registrazione
        onView(withId(R.id.btnRegister)).check(matches(isDisplayed()));
        onView(withId(R.id.btnSelectImage)).check(matches(withEffectiveVisibility(Visibility.VISIBLE)));
    }

    @Test
    public void testRegister_ShowErrorOnEmptyEmail() {
        // Lasciamo i campi vuoti e clicchiamo sul tasto registrazione
        onView(withId(R.id.btnRegister)).perform(click());

        // Verifichiamo che l'EditText del nome mostri l'errore (visto che è il primo controllo nel codice)
        onView(withId(R.id.etNome)).check(matches(hasErrorText("Inserisci il nome")));
    }

    @Test
    public void testRegister_PasswordTooShortError() {
        onView(withId(R.id.etPassword)).perform(typeText("123"), closeSoftKeyboard());

        onView(withId(R.id.btnRegister)).perform(click());

        onView(withId(R.id.etPassword)).check(matches(hasErrorText("Password almeno di 6 caratteri")));
    }

    @Test
    public void testToolbar_BackButton_ClosesActivity() {
        // Click sull'icona indietro della Toolbar
        onView(withContentDescription(androidx.appcompat.R.string.abc_action_bar_up_description)).perform(click());

    }
}
