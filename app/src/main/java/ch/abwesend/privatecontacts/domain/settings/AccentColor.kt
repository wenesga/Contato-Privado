/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.domain.settings

import androidx.annotation.StringRes
import ch.abwesend.privatecontacts.R

enum class AccentColor(@param:StringRes val labelRes: Int) {
    AUTOMATIC(R.string.accent_automatic),
    BLUE(R.string.accent_blue),
    STEEL_BLUE(R.string.accent_steel_blue),
    GREEN(R.string.accent_green),
    TURQUOISE(R.string.accent_turquoise),
    ORANGE(R.string.accent_orange),
    GREY(R.string.accent_grey),
}
