/* Agenda a sincronização em segundo plano. */
package ch.abwesend.privatecontacts.domain.service.interfaces

interface ISyncScheduler {
    /** não faz nada se a sincronização estiver desligada */
    fun syncSoon()
    /** várias mudanças seguidas viram uma sincronização só, poucos segundos depois da última */
    fun syncAfterChange()
    fun updatePeriodicSync()
}
