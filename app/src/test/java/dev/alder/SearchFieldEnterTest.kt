package dev.alder

import android.view.KeyEvent
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Enter in Search belongs to the search, not to TextView's focus search (which crashed in touch mode). */
class SearchFieldEnterTest {
    @Test fun enterInTheFieldIsTakenForPressAndRelease() {
        assertTrue(searchFieldEnter(true, KeyEvent.KEYCODE_ENTER, KeyEvent.ACTION_DOWN, true))
        assertTrue(searchFieldEnter(true, KeyEvent.KEYCODE_ENTER, KeyEvent.ACTION_UP, true))
        assertTrue(searchFieldEnter(true, KeyEvent.KEYCODE_NUMPAD_ENTER, KeyEvent.ACTION_UP, true))
    }

    @Test fun otherKeysViewsAndModifiersAreLeftAlone() {
        assertFalse(searchFieldEnter(false, KeyEvent.KEYCODE_ENTER, KeyEvent.ACTION_UP, true))
        assertFalse(searchFieldEnter(true, KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.ACTION_UP, true))
        assertFalse(searchFieldEnter(true, KeyEvent.KEYCODE_ENTER, KeyEvent.ACTION_UP, false))
        assertFalse(searchFieldEnter(true, KeyEvent.KEYCODE_SPACE, KeyEvent.ACTION_UP, true))
    }
}
