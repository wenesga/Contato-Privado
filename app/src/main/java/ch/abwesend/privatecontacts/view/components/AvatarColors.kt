/*
 * Cor automática do avatar de contato, escolhida pela primeira letra do nome (estilo Google Contatos).
 * A pessoa não escolhe: o contato pode vir do WhatsApp, do chip ou de outro lugar.
 */

package ch.abwesend.privatecontacts.view.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import java.text.Normalizer

/** Tema escuro: as 13 cores cheias do Ciclo Treino (Cinza a Malva), com letra branca. */
private val AVATAR_DARK = listOf(
    0xFF697080, 0xFFA9445A, 0xFFD0645A, 0xFFD9638A, 0xFFD08A45, 0xFF8B7263, 0xFF8C722A,
    0xFF7CB342, 0xFF26A69A, 0xFF4A9BE0, 0xFF5F66A6, 0xFF8E6BD6, 0xFF96708F,
).map { Color(it) }

/** Tema claro: fundo claro com a letra escura do mesmo tom, em dez tons. */
private val AVATAR_LIGHT_HUES = listOf(0f, 25f, 45f, 125f, 165f, 195f, 225f, 265f, 300f, 335f)

class AvatarColors(val container: Color, val content: Color)

/** @return null se o nome não começa com letra; aí vale a cor padrão do tema */
fun avatarColorsFor(name: String, darkTheme: Boolean): AvatarColors? {
    val letter = Normalizer.normalize(name.trim().take(1), Normalizer.Form.NFD)
        .firstOrNull { it.isLetter() }
        ?.uppercaseChar()
    return letter?.takeIf { it in 'A'..'Z' }?.let {
        val index = it - 'A'
        if (darkTheme) {
            AvatarColors(container = AVATAR_DARK[index % AVATAR_DARK.size], content = Color.White)
        } else {
            val hue = AVATAR_LIGHT_HUES[index % AVATAR_LIGHT_HUES.size]
            AvatarColors(container = Color.hsl(hue, 0.60f, 0.86f), content = Color.hsl(hue, 0.65f, 0.24f))
        }
    }
}

fun Color.isDark(): Boolean = luminance() < 0.5f
