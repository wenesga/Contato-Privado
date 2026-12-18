package ch.abwesend.privatecontacts.view.screens.importexport.shared

import ch.abwesend.privatecontacts.view.components.dialogs.DialogText
import com.wenes.tema.relevoBotao
import com.wenes.tema.relevoCartao
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import ch.abwesend.privatecontacts.view.components.dialogs.BottomCardDialog
import ch.abwesend.privatecontacts.view.components.dialogs.DialogButton
import com.wenes.tema.corBotao
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.view.components.CustomCard
import ch.abwesend.privatecontacts.view.components.dialogs.OkDialog
import ch.abwesend.privatecontacts.view.components.text.SectionTitle

object ImportExportScreenComponents {

    /** Título fora do cartão, campos dentro dele com folga de 16 dp. */
    @Composable
    fun ImportExportCategory(@StringRes title: Int, content: @Composable () -> Unit) {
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
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(16.dp),
                ) { content() }
            }
        }
    }

    /** Botão principal da ação do cartão: largura toda, 48 dp, cor de destaque. */
    @Composable
    fun ActionButton(onClick: () -> Unit, text: String) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            colors = corBotao(),
            modifier = Modifier.fillMaxWidth().height(48.dp).relevoBotao(RoundedCornerShape(12.dp)),
        ) { Text(text = text, textAlign = TextAlign.Center) }
    }

    @Composable
    fun ImportExportSuccessDialog(
        @StringRes title: Int,
        @StringRes secondButtonText: Int,
        secondButtonVisible: Boolean,
        onClose: () -> Unit,
        onSecondButton: () -> Unit,
        content: @Composable () -> Unit,
    ) {
        BottomCardDialog(
            title = stringResource(id = title),
            onDismiss = onClose,
            confirmButton = DialogButton(label = stringResource(id = R.string.close), onClick = onClose),
            dismissButton = if (secondButtonVisible) {
                DialogButton(label = stringResource(id = secondButtonText), onClick = onSecondButton)
            } else null,
        ) { content() }

        BackHandler { onClose() }
    }

    @Composable
    fun AndroidPermissionDeniedDialog(closeDialog: () -> Unit) {
        OkDialog(
            title = R.string.import_export_permission_required_title,
            onClose = closeDialog
        ) {
            Column {
                DialogText(text = stringResource(id = R.string.import_export_permission_required_explanation))
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(id = R.string.settings_info_dialog_android_contacts_permission),
                    fontStyle = FontStyle.Italic,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}
