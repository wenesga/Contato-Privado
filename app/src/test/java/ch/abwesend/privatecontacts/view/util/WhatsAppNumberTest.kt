/*
 * Testes do formato de número para o WhatsApp (padrão brasileiro).
 */

package ch.abwesend.privatecontacts.view.util

import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

class WhatsAppNumberTest {
    @Test
    fun `national mobile number with area code gets the country code`() {
        assertThat(toWhatsAppNumber("(62) 99669-2784")).isEqualTo("5562996692784")
    }

    @Test
    fun `international number keeps its digits and loses the plus`() {
        assertThat(toWhatsAppNumber("+55 62 99669-2784")).isEqualTo("5562996692784")
    }

    @Test
    fun `double zero prefix is removed`() {
        assertThat(toWhatsAppNumber("0055 62 99669-2784")).isEqualTo("5562996692784")
    }

    @Test
    fun `leading trunk zero is removed`() {
        assertThat(toWhatsAppNumber("062 99669-2784")).isEqualTo("5562996692784")
    }

    @Test
    fun `old mobile number without the ninth digit gets it`() {
        assertThat(toWhatsAppNumber("(62) 9669-2784")).isEqualTo("5562996692784")
    }

    @Test
    fun `landline stays as it is`() {
        assertThat(toWhatsAppNumber("(62) 3225-1234")).isEqualTo("556232251234")
    }

    @Test
    fun `number without area code is rejected`() {
        assertThat(toWhatsAppNumber("99669-2784")).isNull()
    }

    @Test
    fun `foreign international number is left alone`() {
        assertThat(toWhatsAppNumber("+41 79 123 45 67")).isEqualTo("41791234567")
    }
}
