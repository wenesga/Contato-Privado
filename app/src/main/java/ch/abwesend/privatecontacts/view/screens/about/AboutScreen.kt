/*
 * Tela Sobre: marca, descrição e versão em cima; embaixo, cartões com créditos do projeto
 * original (exigidos pela licença Apache 2.0) e aviso legal.
 */

package ch.abwesend.privatecontacts.view.screens.about

import com.wenes.tema.relevoCartao
import android.content.Context
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.BuildConfig
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.view.model.screencontext.IScreenContextWithGenericNavigation
import ch.abwesend.privatecontacts.view.routing.Screen.AboutTheApp
import ch.abwesend.privatecontacts.view.routing.Screen.Introduction
import ch.abwesend.privatecontacts.view.screens.BaseScreen
import ch.abwesend.privatecontacts.view.util.openLink
import kotlin.contracts.ExperimentalContracts
import com.wenes.tema.textoDestaque

private const val ORIGINAL_PROJECT_URL = "https://github.com/fgubler/PrivateContacts"

@ExperimentalFoundationApi
@ExperimentalContracts
object AboutScreen {
    @Composable
    fun Screen(screenContext: IScreenContextWithGenericNavigation) {
        val context = LocalContext.current
        BaseScreen(screenContext = screenContext, selectedScreen = AboutTheApp) { padding ->
            Column(
                verticalArrangement = Arrangement.spacedBy(20.dp),
                modifier = Modifier
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Header()
                IntroductionEntry { screenContext.navigateToSelfInitializingScreen(Introduction) }
                Credits(context)
                LegalDisclaimer()
            }
        }
    }

    @Composable
    private fun Header() {
        val version = remember { BuildConfig.VERSION_NAME }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = stringResource(id = R.string.app_name),
                modifier = Modifier
                    .size(88.dp)
                    .clip(RoundedCornerShape(24.dp)),
            )
            Text(text = stringResource(id = R.string.app_name), style = MaterialTheme.typography.titleLarge)
            Text(
                text = stringResource(id = R.string.about_app_description),
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp),
            )
            Text(
                text = "${stringResource(id = R.string.version)} $version",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    @Composable
    private fun IntroductionEntry(onClick: () -> Unit) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth().relevoCartao(RoundedCornerShape(16.dp)),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .clickable(onClick = onClick)
                    .padding(16.dp),
            ) {
                Icon(imageVector = Introduction.icon, contentDescription = null)
                Text(text = stringResource(id = Introduction.titleRes))
            }
        }
    }

    @Composable
    private fun Credits(context: Context) {
        AboutCard(title = R.string.about_credit_title) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .clickable { openLink(context, ORIGINAL_PROJECT_URL) }
                    .padding(16.dp),
            ) {
                Text(text = stringResource(id = R.string.about_credit_text))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                        contentDescription = null,
                        tint = textoDestaque(),
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = stringResource(id = R.string.about_credit_link),
                        color = textoDestaque(),
                        style = MaterialTheme.typography.titleSmall,
                    )
                }
            }
        }
    }

    @Composable
    private fun LegalDisclaimer() {
        AboutCard(title = R.string.legal_disclaimer_title) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
                Text(text = stringResource(id = R.string.legal_disclaimer_text), fontStyle = FontStyle.Italic)
                Text(
                    text = stringResource(id = R.string.legal_disclaimer_whatsapp_title),
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(text = stringResource(id = R.string.legal_disclaimer_whatsapp_text), fontStyle = FontStyle.Italic)
            }
        }
    }

    /** Título fora do cartão, cartão com sombra, como nas outras telas */
    @Composable
    private fun AboutCard(title: Int, content: @Composable () -> Unit) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(id = title),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(start = 16.dp, bottom = 8.dp),
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth().relevoCartao(RoundedCornerShape(16.dp)),
            ) { content() }
        }
    }
}
