/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view.routing

import android.widget.Toast
import androidx.navigation.NavHostController
import androidx.navigation.NavOptions
import ch.abwesend.privatecontacts.domain.lib.logging.logger

class GenericRouter(private val navController: NavHostController) {
    fun navigateToScreen(screen: Screen, navOptions: NavOptions? = null): Boolean =
        tryNavigate(screen, navOptions)

    fun navigateUp(): Boolean = navController.navigateUp()

    /** troca de aba: a pilha fica sempre com Contatos embaixo, então voltar leva para Contatos e depois sai */
    fun navigateToTab(screen: Screen): Boolean =
        if (screen == Screen.ContactList) {
            navController.popBackStack(Screen.ContactList.key, inclusive = false)
        } else {
            tryNavigate(
                screen,
                NavOptions.Builder()
                    .setPopUpTo(Screen.ContactList.key, inclusive = false)
                    .setLaunchSingleTop(true)
                    .build()
            )
        }

    private fun tryNavigate(screen: Screen, navOptions: NavOptions? = null): Boolean =
        try {
            navController.navigate(screen.key, navOptions)
            true
        } catch (e: IllegalArgumentException) {
            e.logger.warning("Cannot navigate to '${screen.key}': screen not found")

            Toast
                .makeText(navController.context, "Screen not yet implemented", Toast.LENGTH_SHORT)
                .show()

            false
        }
}
