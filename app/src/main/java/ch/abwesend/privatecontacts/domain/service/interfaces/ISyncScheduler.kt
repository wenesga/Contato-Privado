/* Agenda a sincronização em segundo plano. */
package ch.abwesend.privatecontacts.domain.service.interfaces

interface ISyncScheduler {
    /** não faz nada se a sincronização estiver desligada */
    fun syncSoon()
    fun updatePeriodicSync()
}
