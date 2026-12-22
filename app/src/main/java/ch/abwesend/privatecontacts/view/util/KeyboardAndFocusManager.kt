/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.util

import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/** o teclado aberto por um EditText não fecha pelo controle de teclado do Compose */
fun View.hideKeyboard() {
    context.getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(windowToken, 0)
    rootView.findFocus()?.clearFocus()
}

fun View.isKeyboardVisible(): Boolean =
    ViewCompat.getRootWindowInsets(this)?.isVisible(WindowInsetsCompat.Type.ime()) == true

class KeyboardAndFocusManager(
    private val keyboardController: SoftwareKeyboardController?,
    private val focusManager: FocusManager,
) : FocusManager by focusManager {
    fun closeKeyboardAndClearFocus() {
        keyboardController?.hide()
        focusManager.clearFocus()
    }
}
