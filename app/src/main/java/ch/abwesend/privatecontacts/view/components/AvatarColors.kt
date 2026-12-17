/*
 * Cor automática do avatar de contato, escolhida pela primeira letra do nome (estilo Google Contatos).
 * A pessoa não escolhe: o contato pode vir do WhatsApp, do chip ou de outro lugar.
 */

package ch.abwesend.privatecontacts.view.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import java.text.Normalizer

private val AVATAR_HUES = listOf(0f, 25f, 45f, 125f, 165f, 195f, 225f, 265f, 300f, 335f)

class AvatarColors(val container: Color, val content: Color)

/** @return null se o nome não começa com letra; aí vale a cor padrão do tema */
fun avatarColorsFor(name: String, darkTheme: Boolean): AvatarColors? {
    val letter = Normalizer.normalize(name.trim().take(1), Normalizer.Form.NFD)
        .firstOrNull { it.isLetter() }
        ?.uppercaseChar()
    return letter?.takeIf { it in 'A'..'Z' }?.let {
        val hue = AVATAR_HUES[(it - 'A') % AVATAR_HUES.size]
        if (darkTheme) AvatarColors(Color.hsl(hue, 0.45f, 0.30f), Color.hsl(hue, 0.70f, 0.88f))
        else AvatarColors(Color.hsl(hue, 0.60f, 0.86f), Color.hsl(hue, 0.65f, 0.24f))
    }
}

fun Color.isDark(): Boolean = luminance() < 0.5f
