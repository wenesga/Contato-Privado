/*
 * Cores fixas do app que não vêm do módulo de tema (verde e vermelho de status, cinzas de texto).
 * O resto das cores vem do módulo com.wenes.tema.
 */

package ch.abwesend.privatecontacts.view.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color

val ColorScheme.selectedElement: Color
    get() = primaryContainer

object AppColors {
    val greyText = Color(0xFF7A7F8A)
    val greyBackground = Color(0xFFBBBBBB)
    val goodGreen = Color(0xFF257E5E)
    val dangerRed = Color(0xFFC0392B)
    val transparent = Color.Transparent
}
