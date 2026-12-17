/*
 * Tradução dos nomes de cor de destaque e de fundo escuro guardados por versões antigas do app
 * para os nomes do módulo de tema (com.wenes.tema).
 */

package ch.abwesend.privatecontacts.infrastructure.settings

import com.wenes.tema.CorDestaque
import com.wenes.tema.FundoEscuro

private val legacyAccentNames = mapOf(
    "AUTOMATIC" to CorDestaque.AUTOMATICA,
    "BLUE" to CorDestaque.AZUL,
    "STEEL_BLUE" to CorDestaque.AZUL_ACO,
    "GREEN" to CorDestaque.SALVIA,
    "TURQUOISE" to CorDestaque.TURQUESA,
    "ORANGE" to CorDestaque.MARROM,
    "GREY" to CorDestaque.CINZA,
)

private val legacyBackgroundNames = mapOf(
    "BLACK" to FundoEscuro.PRETO,
    "SLATE" to FundoEscuro.PETROLEO,
    "NAVY" to FundoEscuro.MARINHO,
    "WINE" to FundoEscuro.VINHO,
    "GRAPHITE" to FundoEscuro.GRAFITE,
    "GREEN" to FundoEscuro.VERDE,
    "PURPLE" to FundoEscuro.ROXO,
)

internal fun migrateAccentColor(storedName: String): CorDestaque =
    legacyAccentNames[storedName] ?: CorDestaque.deNome(storedName)

internal fun migrateDarkBackground(storedName: String): FundoEscuro =
    legacyBackgroundNames[storedName] ?: FundoEscuro.deNome(storedName)
