/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.domain.settings

import androidx.annotation.StringRes
import ch.abwesend.privatecontacts.R

enum class DarkBackground(@param:StringRes val labelRes: Int) {
    BLACK(R.string.background_black),
    SLATE(R.string.background_slate),
    NAVY(R.string.background_navy),
    WINE(R.string.background_wine),
    GRAPHITE(R.string.background_graphite),
    GREEN(R.string.background_green),
    PURPLE(R.string.background_purple),
}
