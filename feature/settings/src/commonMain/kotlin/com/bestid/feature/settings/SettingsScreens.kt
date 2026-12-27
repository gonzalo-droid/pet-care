package com.bestid.feature.settings

import com.bestid.core.designsystem.component.LocalUndoController
import com.bestid.core.ui.formatTime
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.bestid.core.designsystem.component.ChoiceSheet
import com.bestid.core.designsystem.component.NavRow
import com.bestid.core.designsystem.component.RowsCard
import com.bestid.core.designsystem.component.SectionTitle
import com.bestid.core.designsystem.component.ThemePicker
import com.bestid.core.domain.port.Appearance
import com.bestid.core.domain.port.AppearanceStore
import com.bestid.core.domain.port.LanguageChoice
import com.bestid.core.domain.port.ThemeChoice
import kotlinx.coroutines.flow.first
import com.bestid.feature.settings.resources.settings_appearance
import com.bestid.feature.settings.resources.settings_theme
import com.bestid.feature.settings.resources.settings_automatic
import com.bestid.feature.settings.resources.settings_theme_light
import com.bestid.feature.settings.resources.settings_theme_dark
import com.bestid.feature.settings.resources.settings_language
import com.bestid.feature.settings.resources.settings_language_title
import com.bestid.feature.settings.resources.settings_language_note
import com.bestid.feature.settings.resources.settings_language_auto_hint
import com.bestid.feature.settings.resources.settings_language_es
import com.bestid.feature.settings.resources.settings_language_en
import com.bestid.feature.settings.resources.settings_data
import com.bestid.feature.settings.resources.settings_delete_hint
import com.bestid.feature.settings.resources.settings_share_hint
import com.bestid.feature.settings.resources.settings_legal
import com.bestid.core.domain.reminder.ObserveNotificationPermission
import com.bestid.core.domain.port.NotificationPermission
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.bestid.core.ui.DeleteFailedCard
import com.bestid.core.ui.SignInViewModel
import com.bestid.core.ui.attempt
import kotlinx.coroutines.flow.asStateFlow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.bestid.core.designsystem.component.ConfirmSheet
import com.bestid.core.designsystem.component.Eyebrow
import com.bestid.core.designsystem.component.FlowScaffold
import com.bestid.core.designsystem.component.InfoCard
import com.bestid.core.designsystem.component.PermissionCard
import com.bestid.core.designsystem.component.PlainCard
import com.bestid.core.designsystem.component.SecondaryButton
import com.bestid.core.designsystem.component.TimeDialog
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.domain.backup.DeleteAllData
import com.bestid.core.domain.reminder.ScheduleTestReminder
import com.bestid.core.domain.usecase.GetAppVersion
import com.bestid.core.domain.usecase.ObserveLastBackup
import com.bestid.core.domain.usecase.ObserveReminderTime
import com.bestid.core.domain.usecase.SetReminderTime
import com.bestid.core.domain.usecase.ShowDeveloperTools
import com.bestid.core.platform.links.AppLinks
import com.bestid.core.platform.links.rememberExternalActions
import com.bestid.core.platform.notification.rememberNotificationPermissionRequester
import com.bestid.core.ui.formatLong
import com.bestid.feature.settings.resources.settings_reminders_state
import com.bestid.feature.settings.resources.settings_reminders_on
import com.bestid.feature.settings.resources.settings_reminders_off
import com.bestid.feature.settings.resources.Res
import com.bestid.feature.settings.resources.settings_about
import com.bestid.feature.settings.resources.settings_about_us
import com.bestid.feature.settings.resources.settings_about_body
import com.bestid.feature.settings.resources.settings_back
import com.bestid.feature.settings.resources.settings_contact
import com.bestid.feature.settings.resources.settings_contact_body
import com.bestid.feature.settings.resources.settings_contact_subject
import com.bestid.feature.settings.resources.settings_privacy_policy
import com.bestid.feature.settings.resources.settings_rate
import com.bestid.feature.settings.resources.settings_share
import com.bestid.feature.settings.resources.settings_share_text
import com.bestid.feature.settings.resources.settings_terms
import com.bestid.feature.settings.resources.settings_backup
import com.bestid.feature.settings.resources.settings_backup_last
import com.bestid.feature.settings.resources.settings_backup_never
import com.bestid.feature.settings.resources.settings_delete_account
import com.bestid.feature.settings.resources.settings_delete_all
import com.bestid.feature.settings.resources.settings_delete_body
import com.bestid.feature.settings.resources.settings_delete_confirm
import com.bestid.feature.settings.resources.settings_delete_title
import com.bestid.feature.settings.resources.settings_licenses
import com.bestid.feature.settings.resources.settings_open_catalog
import com.bestid.feature.settings.resources.settings_privacy_body
import com.bestid.feature.settings.resources.settings_reminder_time
import com.bestid.feature.settings.resources.settings_reminder_time_dialog
import com.bestid.feature.settings.resources.settings_reminder_time_hint
import com.bestid.feature.settings.resources.settings_reminders
import com.bestid.feature.settings.resources.settings_test_reminder
import com.bestid.feature.settings.resources.settings_test_reminder_denied_body
import com.bestid.feature.settings.resources.settings_test_reminder_denied_title
import com.bestid.feature.settings.resources.settings_test_reminder_done
import com.bestid.feature.settings.resources.settings_title
import com.bestid.feature.settings.resources.settings_tools
import com.bestid.feature.settings.resources.settings_version
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

data class SettingsState(
    val reminderTime: LocalTime? = null,
    val lastBackup: LocalDate? = null,
    val version: String = "",
    val showTools: Boolean = false,
    val deleted: Boolean = false,
    val permission: NotificationPermission? = null,
    val appearance: Appearance = Appearance(),
)

/** Ajustes (A1). */
class SettingsViewModel(
    observeTime: ObserveReminderTime,
    observeLastBackup: ObserveLastBackup,
    getVersion: GetAppVersion,
    showTools: ShowDeveloperTools,
    private val setTime: SetReminderTime,
    private val deleteAll: DeleteAllData,
    private val observePermission: ObserveNotificationPermission,
    private val appearance: AppearanceStore,
) : ViewModel() {
    private val deleted = MutableStateFlow(false)
    private val permission = MutableStateFlow<NotificationPermission?>(null)
    private val _deleteFailed = MutableStateFlow(false)

    /** "Borrar todos los datos" falló: los datos siguen y se muestra el aviso. */
    val deleteFailed: StateFlow<Boolean> = _deleteFailed.asStateFlow()

    val state: StateFlow<SettingsState> = combine(observeTime(), observeLastBackup(), deleted, permission, appearance.appearance) { time, last, gone, perm, look ->
        SettingsState(time, last?.toLocalDateTime(TimeZone.currentSystemDefault())?.date, getVersion(), showTools(), gone, perm, look)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsState(version = getVersion(), showTools = showTools()))

    fun refreshPermission() {
        viewModelScope.launch { permission.value = observePermission() }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch { setTime(LocalTime(hour, minute)) }
    }

    fun setTheme(theme: ThemeChoice) {
        viewModelScope.launch { appearance.set(appearance.appearance.first().copy(theme = theme)) }
    }

    fun setLanguage(language: LanguageChoice) {
        viewModelScope.launch { appearance.set(appearance.appearance.first().copy(language = language)) }
    }

    fun deleteEverything() {
        viewModelScope.launch {
            attempt { deleteAll() }
                .onSuccess { deleted.value = true }
                .onFailure { _deleteFailed.value = true }
        }
    }
}

/**
 * Ajustes (A1): cuenta, apariencia, avisos, tus datos, BestID y legal. Las herramientas de prueba solo
 * salen en desarrollo (D26).
 */
@Composable
fun SettingsScreen(
    onClose: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenCatalog: () -> Unit,
    onOpenLicenses: () -> Unit,
    onOpenAccount: () -> Unit,
    onDeletedAll: () -> Unit,
    viewModel: SettingsViewModel = koinViewModel(),
    signIn: SignInViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val deleteFailed by viewModel.deleteFailed.collectAsStateWithLifecycle()
    val account by signIn.account.collectAsStateWithLifecycle()
    var editTime by remember { mutableStateOf(false) }
    var editLanguage by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    val external = rememberExternalActions()
    val requester = rememberNotificationPermissionRequester { viewModel.refreshPermission() }
    LifecycleResumeEffect(Unit) {
        viewModel.refreshPermission()
        onPauseOrDispose { }
    }

    val undo = LocalUndoController.current
    LaunchedEffect(state.deleted) {
        if (!state.deleted) return@LaunchedEffect
        // Lo que ofrecía deshacer ya no existe, y taparía los botones de la Bienvenida.
        undo.hostState.currentSnackbarData?.dismiss()
        onDeletedAll()
    }

    FlowScaffold(
        title = stringResource(Res.string.settings_title),
        onClose = onClose,
        closeIcon = BestIdIcons.ArrowBack,
        closeDescription = stringResource(Res.string.settings_back),
        palette = BestIdTheme.colors.brand,
    ) {
        AccountCard(account, signIn, onOpen = onOpenAccount)

        SectionTitle(stringResource(Res.string.settings_appearance))
        PlainCard {
            Text(stringResource(Res.string.settings_theme), style = BestIdTheme.typography.bodyStrong)
            ThemePicker(
                labels = listOf(Res.string.settings_automatic, Res.string.settings_theme_light, Res.string.settings_theme_dark).map { stringResource(it) },
                selectedIndex = state.appearance.theme.ordinal,
                onSelect = { viewModel.setTheme(ThemeChoice.entries[it]) },
            )
            HorizontalDivider(color = BestIdTheme.colors.line)
            NavRow(
                stringResource(Res.string.settings_language),
                subtitle = languageNames()[state.appearance.language.ordinal].first,
                icon = BestIdIcons.Globe,
                onClick = { editLanguage = true },
            )
        }

        SectionTitle(stringResource(Res.string.settings_reminders))
        RowsCard(
            state.permission?.let { permission ->
                {
                    NavRow(
                        stringResource(Res.string.settings_reminders_state),
                        subtitle = stringResource(if (permission == NotificationPermission.GRANTED) Res.string.settings_reminders_on else Res.string.settings_reminders_off),
                        icon = BestIdIcons.Notifications,
                        onClick = if (permission == NotificationPermission.NOT_DETERMINED) requester::request else requester::openSettings,
                    )
                }
            },
            {
                NavRow(
                    stringResource(Res.string.settings_reminder_time),
                    subtitle = state.reminderTime?.let { it.formatTime() }.orEmpty(),
                    icon = BestIdIcons.Clock,
                    onClick = { editTime = true },
                )
            },
        )
        Text(stringResource(Res.string.settings_reminder_time_hint), style = BestIdTheme.typography.support, color = BestIdTheme.colors.muted)

        SectionTitle(stringResource(Res.string.settings_data))
        if (deleteFailed) DeleteFailedCard()
        RowsCard(
            {
                NavRow(
                    stringResource(Res.string.settings_backup),
                    subtitle = state.lastBackup?.let { stringResource(Res.string.settings_backup_last, it.formatLong()) }
                        ?: stringResource(Res.string.settings_backup_never),
                    icon = BestIdIcons.Archive,
                    onClick = onOpenBackup,
                )
            },
            {
                NavRow(
                    stringResource(Res.string.settings_delete_all),
                    subtitle = stringResource(Res.string.settings_delete_hint),
                    icon = BestIdIcons.Delete,
                    destructive = true,
                    onClick = { confirmDelete = true },
                )
            },
        )

        val shareText = stringResource(Res.string.settings_share_text, AppLinks.DOWNLOAD)
        val subject = stringResource(Res.string.settings_contact_subject)
        val body = stringResource(Res.string.settings_contact_body, state.version, external.deviceInfo)
        SectionTitle(stringResource(Res.string.settings_about))
        RowsCard(
            { NavRow(stringResource(Res.string.settings_share), subtitle = stringResource(Res.string.settings_share_hint), icon = BestIdIcons.Share, onClick = { external.shareText(shareText) }) },
            { NavRow(stringResource(Res.string.settings_rate), icon = BestIdIcons.Star, onClick = external::openStoreReview) },
            { NavRow(stringResource(Res.string.settings_contact), icon = BestIdIcons.Mail, onClick = { external.email(AppLinks.SUPPORT_EMAIL, subject, body) }) },
            { NavRow(stringResource(Res.string.settings_about_us), icon = BestIdIcons.Info, onClick = { external.openWebPage(AppLinks.ABOUT_US) }) },
        )

        SectionTitle(stringResource(Res.string.settings_legal))
        // AJU-01: páginas de nekodojo.app (NEK-01). Deben responder antes de cerrar la release (PUB-06).
        RowsCard(
            { NavRow(stringResource(Res.string.settings_privacy_policy), icon = BestIdIcons.Lock, onClick = { external.openWebPage(AppLinks.PRIVACY) }) },
            { NavRow(stringResource(Res.string.settings_terms), icon = BestIdIcons.Document, onClick = { external.openWebPage(AppLinks.TERMS) }) },
            { NavRow(stringResource(Res.string.settings_licenses), icon = BestIdIcons.Code, onClick = onOpenLicenses) },
        )
        Text(stringResource(Res.string.settings_privacy_body), style = BestIdTheme.typography.support, color = BestIdTheme.colors.muted)
        Text(
            stringResource(Res.string.settings_version, state.version) + "\n" + stringResource(Res.string.settings_about_body),
            style = BestIdTheme.typography.support,
            color = BestIdTheme.colors.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        if (state.showTools) {
            Eyebrow(stringResource(Res.string.settings_tools))
            SecondaryButton(text = stringResource(Res.string.settings_open_catalog), onClick = onOpenCatalog)
            TestReminderButton()
        }
    }

    if (editLanguage) {
        ChoiceSheet(
            title = stringResource(Res.string.settings_language_title),
            options = languageNames(),
            selectedIndex = state.appearance.language.ordinal,
            onSelect = {
                editLanguage = false
                viewModel.setLanguage(LanguageChoice.entries[it])
            },
            onDismiss = { editLanguage = false },
            note = stringResource(Res.string.settings_language_note),
        )
    }

    val time = state.reminderTime
    if (editTime && time != null) {
        TimeDialog(
            title = stringResource(Res.string.settings_reminder_time_dialog),
            initialHour = time.hour,
            initialMinute = time.minute,
            onConfirm = { h, m ->
                editTime = false
                viewModel.setReminderTime(h, m)
            },
            onDismiss = { editTime = false },
        )
    }

    if (confirmDelete) {
        ConfirmSheet(
            title = stringResource(Res.string.settings_delete_title),
            body = stringResource(Res.string.settings_delete_body) +
                if (account != null) " " + stringResource(Res.string.settings_delete_account) else "",
            confirmText = stringResource(Res.string.settings_delete_confirm),
            destructive = true,
            onConfirm = {
                confirmDelete = false
                viewModel.deleteEverything()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

/** En el orden de [LanguageChoice]. Cada idioma con su propio nombre, para encontrarlo desde el otro. */
@Composable
private fun languageNames(): List<Pair<String, String?>> = listOf(
    stringResource(Res.string.settings_automatic) to stringResource(Res.string.settings_language_auto_hint),
    stringResource(Res.string.settings_language_es) to null,
    stringResource(Res.string.settings_language_en) to null,
)

/**
 * Herramienta de desarrollo para la prueba de M2 (D26): programa un aviso en 1 minuto (pide el
 * permiso si falta) para comprobar que llega con la app cerrada y tras reiniciar el teléfono.
 */
@Composable
private fun TestReminderButton() {
    val scheduleTest = koinInject<ScheduleTestReminder>()
    val scope = rememberCoroutineScope()
    var scheduled by remember { mutableStateOf(false) }
    var denied by remember { mutableStateOf(false) }
    val requester = rememberNotificationPermissionRequester { granted ->
        denied = !granted
        if (granted) {
            scope.launch {
                scheduleTest()
                scheduled = true
            }
        }
    }
    SecondaryButton(
        text = stringResource(Res.string.settings_test_reminder),
        onClick = requester::request,
        icon = BestIdIcons.Notifications,
    )
    if (scheduled) {
        InfoCard(icon = BestIdIcons.CheckCircle) {
            Text(stringResource(Res.string.settings_test_reminder_done), style = BestIdTheme.typography.body)
        }
    }
    // Sin permiso el aviso no puede llegar: se dice en vez de no hacer nada.
    if (denied) {
        PermissionCard(
            title = stringResource(Res.string.settings_test_reminder_denied_title),
            body = stringResource(Res.string.settings_test_reminder_denied_body),
            onOpenSettings = requester::openSettings,
        )
    }
}
