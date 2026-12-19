package ch.abwesend.privatecontacts.view.util

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun getSafeAreaPadding(): PaddingValues = WindowInsets.safeContent.asPaddingValues()

@Composable
fun getSafeAreaPaddingStart(safeAreaPadding: PaddingValues = getSafeAreaPadding()): Dp =
    safeAreaPadding.calculateStartPadding(LocalLayoutDirection.current)

@Composable
fun getSafeAreaPaddingEnd(safeAreaPadding: PaddingValues = getSafeAreaPadding()): Dp =
    safeAreaPadding.calculateEndPadding(LocalLayoutDirection.current)

@Composable
fun Modifier.setMainContentSafeAreaPadding(
    addHorizontalPadding: Boolean,
    bottomBarHandlesInsets: Boolean = false,
    safeArea: PaddingValues = getSafeAreaPadding()
): Modifier {
    // safeArea already unions the IME inset, so its bottom padding covers the keyboard case
    val bottomPadding = if (bottomBarHandlesInsets) {
        WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    } else {
        // safeContent reserves the whole gesture zone at the bottom, which shows up as an empty strip
        WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding()
    }
    return background(MaterialTheme.colorScheme.background)
        .padding(
            start = if (addHorizontalPadding) getSafeAreaPaddingStart(safeArea) else 0.dp,
            end = if (addHorizontalPadding) getSafeAreaPaddingEnd(safeArea) else 0.dp,
            bottom = bottomPadding,
        )
}
