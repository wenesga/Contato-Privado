// Registro remoto desligado: todas as chamadas são vazias, nada sai do aparelho.
package ch.abwesend.privatecontacts.domain.lib.logging

import android.content.Context

class RemoteLoggingHelper : IRemoteLoggingHelper {
    override fun logErrorToCrashlytics(t: Throwable) {
        // Sem envio remoto de erros: este app não manda dados a ninguém
    }

    override fun logMessageToCrashlytics(message: String) {
        // Sem envio remoto de erros: este app não manda dados a ninguém
    }

    override fun enableCrashlytics(context: Context, enable: Boolean) {
        // Sem envio remoto de erros: este app não manda dados a ninguém
    }
}
