/*
 * Deixa um número de telefone no formato que o WhatsApp aceita: só dígitos, com código do país.
 * Padrão brasileiro: 55 + DDD (2 dígitos) + número (8 dígitos fixo, 9 dígitos celular).
 */

package ch.abwesend.privatecontacts.view.util

private const val BRAZIL_COUNTRY_CODE = "55"
private const val INTERNATIONAL_PREFIX = "00"
private const val AREA_CODE_LENGTH = 2
private const val LANDLINE_LENGTH = 8
private const val MOBILE_LENGTH = 9
private const val MOBILE_EXTRA_DIGIT = '9'
private val MOBILE_FIRST_DIGITS_WITHOUT_EXTRA = '6'..'9' // celular antigo, sem o nono dígito

/** @return o número só com dígitos e com código do país, ou null se não der para completar com segurança */
fun toWhatsAppNumber(rawNumber: String): String? {
    val trimmed = rawNumber.trim()
    val digits = trimmed.filter { it.isDigit() }
    val withCountryCode = when {
        trimmed.startsWith("+") -> digits
        digits.startsWith(INTERNATIONAL_PREFIX) -> digits.removePrefix(INTERNATIONAL_PREFIX)
        else -> completeNationalNumber(digits.trimStart('0'))
    }
    return withCountryCode?.takeIf { it.length in 8..15 }?.let { fixBrazilianMobile(it) }
}

/** Número sem código do país: só serve se tiver DDD (10 ou 11 dígitos); sem DDD não dá para adivinhar. */
private fun completeNationalNumber(digits: String): String? = when {
    digits.startsWith(BRAZIL_COUNTRY_CODE) && digits.length in 12..13 -> digits // já vinha com o 55
    digits.length == AREA_CODE_LENGTH + LANDLINE_LENGTH || digits.length == AREA_CODE_LENGTH + MOBILE_LENGTH ->
        BRAZIL_COUNTRY_CODE + digits
    else -> null
}

/** Celular brasileiro antigo (8 dígitos começando em 6 a 9) ganha o nono dígito depois do DDD. */
private fun fixBrazilianMobile(number: String): String {
    val subscriberStart = BRAZIL_COUNTRY_CODE.length + AREA_CODE_LENGTH
    val isOldBrazilianMobile = number.startsWith(BRAZIL_COUNTRY_CODE) &&
        number.length == subscriberStart + LANDLINE_LENGTH &&
        number[subscriberStart] in MOBILE_FIRST_DIGITS_WITHOUT_EXTRA
    return if (isOldBrazilianMobile) number.substring(0, subscriberStart) + MOBILE_EXTRA_DIGIT + number.substring(subscriberStart)
    else number
}
