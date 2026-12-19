/*
 * Private Contacts
 * Copyright (c) 2022.
 * Florian Gubler
 */

package ch.abwesend.privatecontacts.view

import ch.abwesend.privatecontacts.domain.service.interfaces.ISyncScheduler
import android.content.Intent
import android.graphics.Color.TRANSPARENT
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.IntentCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import ch.abwesend.privatecontacts.R
import ch.abwesend.privatecontacts.domain.lib.logging.logger
import ch.abwesend.privatecontacts.domain.settings.AppTheme
import ch.abwesend.privatecontacts.view.theme.toThemeMode
import com.wenes.tema.TemaPadrao
import ch.abwesend.privatecontacts.domain.settings.ISettingsState
import ch.abwesend.privatecontacts.domain.settings.Settings
import ch.abwesend.privatecontacts.domain.settings.SettingsState
import ch.abwesend.privatecontacts.domain.util.getAnywhereWithParams
import ch.abwesend.privatecontacts.domain.util.injectAnywhere
import ch.abwesend.privatecontacts.view.ImportContactsFromIntentComponents.ObserveVcfImportResult
import ch.abwesend.privatecontacts.view.components.LoadingIndicatorFullWidth
import ch.abwesend.privatecontacts.view.initialization.BackupMessagesDialog
import ch.abwesend.privatecontacts.view.initialization.CallPermissionHandler
import ch.abwesend.privatecontacts.view.initialization.InfoDialogs
import ch.abwesend.privatecontacts.view.initialization.InitializationState
import ch.abwesend.privatecontacts.view.initialization.InitializationState.BackupMessagesDialog
import ch.abwesend.privatecontacts.view.initialization.InitializationState.CallPermissionsDialog
import ch.abwesend.privatecontacts.view.initialization.InitializationState.InfoDialogState
import ch.abwesend.privatecontacts.view.initialization.InitializationState.Initialized
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.CANCELLED
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.DENIED
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.ERROR
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.NOT_AUTHENTICATED
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.NO_DEVICE_AUTHENTICATION_REGISTERED
import ch.abwesend.privatecontacts.view.model.AuthenticationStatus.SUCCESS
import ch.abwesend.privatecontacts.view.model.screencontext.ScreenContext
import ch.abwesend.privatecontacts.view.permission.AndroidContactPermissionHelper
import ch.abwesend.privatecontacts.view.permission.CallPermissionHelper
import ch.abwesend.privatecontacts.view.permission.CallScreeningRoleHelper
import ch.abwesend.privatecontacts.view.permission.PermissionProvider
import ch.abwesend.privatecontacts.view.routing.GenericRouter
import ch.abwesend.privatecontacts.view.routing.MainNavHost
import ch.abwesend.privatecontacts.view.screens.contactdetail.ContactDetailViewModel
import ch.abwesend.privatecontacts.view.screens.contactedit.ContactEditViewModel
import ch.abwesend.privatecontacts.view.screens.contactgroup.ContactGroupListViewModel
import ch.abwesend.privatecontacts.view.screens.contactlist.ContactListViewModel
import ch.abwesend.privatecontacts.view.screens.importexport.export.ContactExportViewModel
import ch.abwesend.privatecontacts.view.screens.importexport.import.ContactImportViewModel
import ch.abwesend.privatecontacts.view.screens.settings.SettingsViewModel
import ch.abwesend.privatecontacts.view.util.authenticateWithBiometrics
import ch.abwesend.privatecontacts.view.util.observeAsNullableState
import ch.abwesend.privatecontacts.view.util.tryChangeAppLanguage
import kotlinx.coroutines.FlowPreview
import kotlin.contracts.ExperimentalContracts
import com.wenes.tema.textoDestaque

private const val FILE_PERMISSION_FLAG = Intent.FLAG_GRANT_READ_URI_PERMISSION

@ExperimentalFoundationApi
@ExperimentalContracts
@FlowPreview
class MainActivity : AppCompatActivity() {
    private val syncScheduler: ISyncScheduler by injectAnywhere()
    private val callPermissionHelper: CallPermissionHelper by injectAnywhere()
    private val contactPermissionHelper: AndroidContactPermissionHelper by injectAnywhere()
    private val callScreeningRoleHelper: CallScreeningRoleHelper by injectAnywhere()

    private val viewModel: MainViewModel by viewModels()
    private val contactListViewModel: ContactListViewModel by viewModels()
    private val contactGroupListViewModel: ContactGroupListViewModel by viewModels()
    private val contactDetailViewModel: ContactDetailViewModel by viewModels()
    private val contactEditViewModel: ContactEditViewModel by viewModels()
    private val settingsViewModel: SettingsViewModel by viewModels()
    private val exportViewModel: ContactExportViewModel by viewModels()
    private val importViewModel: ContactImportViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(lightScrim = TRANSPARENT, darkScrim = TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(
                lightScrim = TRANSPARENT,
                darkScrim = TRANSPARENT
            ),
        )
        logger.info("Main activity started")

        callPermissionHelper.setupObservers(this)
        contactPermissionHelper.setupObservers(this)
        callScreeningRoleHelper.setupObserver(this)

        handleIncomingIntent(intent)

        setContent {
            val initializationState by viewModel.initializationState
            val settings by Settings.observeAsNullableState()
            val isDarkTheme = isDarkTheme(settings)

            LaunchedEffect(isDarkTheme) { applySystemBarStyle(isDarkTheme) }

            val themeSettings = settings ?: SettingsState.defaultSettings

            TemaPadrao(
                modo = themeSettings.appTheme.toThemeMode(),
                cor = themeSettings.accentColor,
                cheia = themeSettings.classicColorStyle,
                fundo = themeSettings.darkBackground,
            ) {
                settings?.let {
                    AppPreInitialization(it)
                    MainContent(initializationState, viewModel, it) { viewModel.goToNextState() }
                } ?: InitialLoadingView()
            }
        }
    }

    /** the system-bar icons need to follow the theme of the app, not the one of the system */
    private fun applySystemBarStyle(isDarkTheme: Boolean) {
        val style = SystemBarStyle.auto(lightScrim = TRANSPARENT, darkScrim = TRANSPARENT) { isDarkTheme }
        enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
        // sem isso, o Android pinta uma faixa branca atrás da barra de gestos no tema claro
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }
    }

    // busca as mudanças do outro aparelho ao abrir e envia as deste ao sair
    override fun onStart() {
        super.onStart()
        syncScheduler.updatePeriodicSync()
        syncScheduler.syncSoon()
    }

    override fun onStop() {
        super.onStop()
        syncScheduler.syncSoon()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(newIntent: Intent?) {
        val action = newIntent?.action ?: return

        when (action) {
            Intent.ACTION_VIEW -> newIntent.data?.let {
                logger.info("Opening vCard file: $it")
                grantUriPermission(packageName, it, FILE_PERMISSION_FLAG)
                viewModel.parseVcfFile(it)
            }
            Intent.ACTION_SEND -> IntentCompat.getParcelableExtra(newIntent, Intent.EXTRA_STREAM, Uri::class.java)?.let {
                logger.info("Sharing vCard file: $it")
                viewModel.parseVcfFile(it)
            }
        }
    }

    @Composable
    private fun isDarkTheme(settings: ISettingsState?): Boolean =
        when (settings?.appTheme ?: SettingsState.defaultSettings.appTheme) {
            AppTheme.LIGHT_MODE -> false
            AppTheme.DARK_MODE -> true
            AppTheme.SYSTEM_SETTINGS -> isSystemInDarkTheme()
        }

    @Composable
    private fun AppPreInitialization(settings: ISettingsState) {
        val context = LocalContext.current
        LaunchedEffect(Unit) {
            viewModel.updateAppStatistics(settings)
            context.tryChangeAppLanguage(Settings.current.appLanguage)
        }
    }

    @Composable
    private fun MainContent(
        initializationState: InitializationState,
        viewModel: MainViewModel,
        settings: ISettingsState,
        nextState: () -> Unit,
    ) {
        LaunchedEffect(Unit) {
            handleAuthentication(settings, viewModel)
        }

        val navController = rememberNavController()
        val screenContext = createScreenContext(navController, settings)

        AuthenticatedContent(settings) {
            MainNavHost(
                navController = navController,
                screenContext = screenContext,
            )

            ObserveVcfImportResult(viewModel, screenContext) {
                revokeUriPermission(it, FILE_PERMISSION_FLAG)
            }

            when (initializationState) {
                is InitializationState.InitialState -> {
                    LaunchedEffect(Unit) { nextState() }
                }
                is BackupMessagesDialog -> {
                    if (initializationState.messages.isEmpty()) {
                        nextState()
                    } else {
                        BackupMessagesDialog(initializationState.messages) { nextState() }
                    }
                }
                is InfoDialogState -> InfoDialogs(initializationState, settings) { nextState() }
                is CallPermissionsDialog -> CallPermissionHandler(
                    settings = settings,
                    permissionHelper = callPermissionHelper,
                    roleHelper = callScreeningRoleHelper,
                ) { nextState() }
                is Initialized -> { /* nothing to do */ }
            }
        }
    }

    private fun handleAuthentication(settings: ISettingsState, viewModel: MainViewModel) {
        if (settings.authenticationRequired) {
            val authenticationFlow = authenticateWithBiometrics(
                activity = this,
                promptTitle = getString(R.string.app_name),
                promptDescription = getString(R.string.authentication_required_prompt_description)
            )
            viewModel.handleAuthenticationResult(authenticationFlow)
        } else {
            viewModel.grantAccessWithoutAuthentication()
        }
    }

    @Composable
    private fun AuthenticatedContent(settings: ISettingsState, content: @Composable () -> Unit) {
        when (viewModel.authenticationStatus.value) {
            SUCCESS, NO_DEVICE_AUTHENTICATION_REGISTERED -> content()
            NOT_AUTHENTICATED -> Unit // wait for authentication-result
            CANCELLED, DENIED, ERROR -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Text(text = stringResource(id = R.string.authentication_failed))
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(onClick = { handleAuthentication(settings, viewModel) }) {
                        Text(text = stringResource(id = R.string.try_again))
                    }
                }
            }
        }
    }

    @Composable
    private fun InitialLoadingView() {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 10.dp),
        ) {
            Image(
                painter = painterResource(id = R.drawable.app_logo),
                contentDescription = stringResource(id = R.string.app_name),
                modifier = Modifier.size(160.dp)
            )
            Text(
                text = stringResource(id = R.string.app_name),
                modifier = Modifier.padding(top = 10.dp),
                color = textoDestaque(),
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(20.dp))
            LoadingIndicatorFullWidth(loadingIndicatorSize = 75.dp)
        }
    }

    private fun createScreenContext(
        navController: NavHostController,
        settings: ISettingsState
    ): ScreenContext {
        val router: GenericRouter = getAnywhereWithParams(navController)
        val permissionProvider = PermissionProvider(
            callPermissionHelper,
            contactPermissionHelper,
            callScreeningRoleHelper
        )
        return ScreenContext(
            genericRouter = router,
            settings = settings,
            permissionProvider = permissionProvider,
            contactListViewModel = contactListViewModel,
            contactGroupListViewModel = contactGroupListViewModel,
            contactDetailViewModel = contactDetailViewModel,
            contactEditViewModel = contactEditViewModel,
            settingsViewModel = settingsViewModel,
            exportViewModel = exportViewModel,
            importViewModel = importViewModel,
        )
    }
}
