package com.bestid.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.bestid.core.designsystem.component.ConfirmSheet
import com.bestid.core.designsystem.component.FlowScaffold
import com.bestid.core.designsystem.component.PetMedals
import com.bestid.core.designsystem.component.PlainCard
import com.bestid.core.designsystem.component.SecondaryButton
import com.bestid.core.designsystem.component.SectionTitle
import com.bestid.core.designsystem.component.TextAction
import com.bestid.core.designsystem.component.dashedCircle
import com.bestid.core.designsystem.icon.BestIdIcons
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.domain.port.Account
import com.bestid.core.domain.port.Accounts
import com.bestid.core.domain.port.IdentitySource
import com.bestid.core.domain.port.OtherAccountException
import com.bestid.core.domain.port.SignInProvider
import com.bestid.core.domain.usecase.ObserveLastBackup
import com.bestid.core.domain.usecase.ObservePets
import com.bestid.core.domain.usecase.SelectPet
import com.bestid.core.model.Pet
import com.bestid.core.platform.account.rememberIdentitySource
import com.bestid.core.ui.ProblemCard
import com.bestid.core.ui.SignInButtons
import com.bestid.core.ui.SignInViewModel
import com.bestid.core.ui.attempt
import com.bestid.core.ui.formatLong
import com.bestid.core.ui.toSelectorItem
import com.bestid.feature.settings.resources.Res
import com.bestid.feature.settings.resources.account_data
import com.bestid.feature.settings.resources.account_data_body
import com.bestid.feature.settings.resources.account_data_title
import com.bestid.feature.settings.resources.account_delete
import com.bestid.feature.settings.resources.account_delete_body
import com.bestid.feature.settings.resources.account_delete_failed_body
import com.bestid.feature.settings.resources.account_delete_failed_title
import com.bestid.feature.settings.resources.account_delete_keep
import com.bestid.feature.settings.resources.account_delete_other_body
import com.bestid.feature.settings.resources.account_delete_pets
import com.bestid.feature.settings.resources.account_delete_title
import com.bestid.feature.settings.resources.account_deleting
import com.bestid.feature.settings.resources.account_guest_body
import com.bestid.feature.settings.resources.account_guest_title
import com.bestid.feature.settings.resources.account_pets
import com.bestid.feature.settings.resources.account_provider
import com.bestid.feature.settings.resources.account_sign_out
import com.bestid.feature.settings.resources.account_sign_out_hint
import com.bestid.feature.settings.resources.account_title
import com.bestid.feature.settings.resources.provider_apple
import com.bestid.feature.settings.resources.provider_google
import com.bestid.feature.settings.resources.settings_back
import com.bestid.feature.settings.resources.settings_backup
import com.bestid.feature.settings.resources.settings_backup_last
import com.bestid.feature.settings.resources.settings_backup_never
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

enum class DeleteAccountProblem { FAILED, OTHER_ACCOUNT }

data class AccountState(
    /** `false` hasta leer la cuenta: antes de eso, no tenerla no significa que se cerró. */
    val loaded: Boolean = false,
    val account: Account? = null,
    val pets: List<Pet> = emptyList(),
    val lastBackup: LocalDate? = null,
    val deleting: Boolean = false,
    val problem: DeleteAccountProblem? = null,
)

/** Tu cuenta (A3). */
class AccountViewModel(
    private val accounts: Accounts,
    observePets: ObservePets,
    observeLastBackup: ObserveLastBackup,
    private val selectPet: SelectPet,
) : ViewModel() {
    private val local = MutableStateFlow(AccountState(loaded = true))

    val state: StateFlow<AccountState> =
        combine(accounts.account, observePets(), observeLastBackup(), local) { account, pets, last, s ->
            s.copy(account = account, pets = pets, lastBackup = last?.toLocalDateTime(TimeZone.currentSystemDefault())?.date)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AccountState())

    fun select(petId: String) {
        viewModelScope.launch { selectPet(petId) }
    }

    fun signOut() {
        viewModelScope.launch { accounts.signOut() }
    }

    /** Vuelve a pedir la identidad con el mismo proveedor: confirma quién es antes de borrar. */
    fun delete(source: IdentitySource) {
        val provider = state.value.account?.provider ?: return
        if (local.value.deleting) return
        local.update { it.copy(deleting = true, problem = null) }
        viewModelScope.launch {
            val result = attempt { source.ask(provider)?.let { accounts.delete(it) } }
            val problem = result.exceptionOrNull()?.let {
                if (it is OtherAccountException) DeleteAccountProblem.OTHER_ACCOUNT else DeleteAccountProblem.FAILED
            }
            local.update { it.copy(deleting = false, problem = problem) }
        }
    }
}

/** La cuenta en Ajustes: con quién se entró (abre Tu cuenta) o, como invitado, los botones para entrar. */
@Composable
internal fun AccountCard(account: Account?, signIn: SignInViewModel, onOpen: () -> Unit) {
    val source = rememberIdentitySource()
    when {
        account != null -> PlainCard(onClick = onOpen, onClickLabel = stringResource(Res.string.account_title), showChevron = true) {
            Who(account)
        }
        source.providers.isNotEmpty() -> PlainCard {
            Row(horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(BestIdTheme.sizes.avatarMedium).dashedCircle(BestIdTheme.colors.primary), contentAlignment = Alignment.Center) {
                    Icon(painterResource(BestIdIcons.Person), contentDescription = null, tint = BestIdTheme.colors.primary)
                }
                Column {
                    Text(stringResource(Res.string.account_guest_title), style = BestIdTheme.typography.subtitle)
                    Text(stringResource(Res.string.account_guest_body), style = BestIdTheme.typography.support, color = BestIdTheme.colors.muted)
                }
            }
            SignInButtons(source, signIn)
        }
    }
}

/** Inicial, nombre y correo. Apple solo da el nombre la primera vez: sin él, manda el correo. */
@Composable
private fun Who(account: Account) {
    val title = account.name ?: account.email ?: stringResource(Res.string.account_title)
    Row(horizontalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(BestIdTheme.sizes.avatarMedium).background(BestIdTheme.colors.primary, BestIdTheme.shapes.pill).clearAndSetSemantics {},
            contentAlignment = Alignment.Center,
        ) { Text(title.take(1).uppercase(), style = BestIdTheme.typography.subtitle, color = BestIdTheme.colors.onPrimary) }
        Column(Modifier.weight(1f)) {
            Text(title, style = BestIdTheme.typography.subtitle)
            account.email?.takeIf { it != title }?.let {
                Text(it, style = BestIdTheme.typography.support, color = BestIdTheme.colors.muted)
            }
        }
    }
}

/**
 * Tu cuenta (A3): quién entró, sus mascotas, dónde están los datos, cerrar sesión y eliminar la cuenta
 * (lo piden las dos tiendas). Al quedarse sin cuenta, vuelve a Ajustes.
 */
@Composable
internal fun AccountScreen(
    onClose: () -> Unit,
    onOpenBackup: () -> Unit,
    onOpenPet: () -> Unit,
    onAddPet: () -> Unit,
    viewModel: AccountViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val source = rememberIdentitySource()
    var confirmDelete by remember { mutableStateOf(false) }
    LaunchedEffect(state.loaded, state.account) { if (state.loaded && state.account == null) onClose() }

    FlowScaffold(
        title = stringResource(Res.string.account_title),
        onClose = onClose,
        closeIcon = BestIdIcons.ArrowBack,
        closeDescription = stringResource(Res.string.settings_back),
    ) {
        val account = state.account ?: return@FlowScaffold
        val provider = stringResource(if (account.provider == SignInProvider.APPLE) Res.string.provider_apple else Res.string.provider_google)
        PlainCard {
            Who(account)
            Text(stringResource(Res.string.account_provider, provider), style = BestIdTheme.typography.support, color = BestIdTheme.colors.muted)
        }

        SectionTitle(stringResource(Res.string.account_pets))
        PlainCard {
            PetMedals(
                pets = state.pets.map { it.toSelectorItem() },
                onSelect = {
                    viewModel.select(it)
                    onOpenPet()
                },
                onAdd = onAddPet,
            )
        }

        SectionTitle(stringResource(Res.string.account_data))
        PlainCard(onClick = onOpenBackup, onClickLabel = stringResource(Res.string.settings_backup), showChevron = true) {
            Text(stringResource(Res.string.account_data_title), style = BestIdTheme.typography.bodyStrong)
            Text(
                state.lastBackup?.let { stringResource(Res.string.settings_backup_last, it.formatLong()) }
                    ?: stringResource(Res.string.settings_backup_never),
                style = BestIdTheme.typography.support,
                color = BestIdTheme.colors.muted,
            )
            Text(stringResource(Res.string.account_data_body), style = BestIdTheme.typography.support, color = BestIdTheme.colors.muted)
        }

        SecondaryButton(stringResource(Res.string.account_sign_out), onClick = viewModel::signOut, enabled = !state.deleting)
        Text(
            stringResource(Res.string.account_sign_out_hint),
            style = BestIdTheme.typography.support,
            color = BestIdTheme.colors.muted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        state.problem?.let { problem ->
            ProblemCard(
                stringResource(Res.string.account_delete_failed_title),
                stringResource(
                    if (problem == DeleteAccountProblem.OTHER_ACCOUNT) Res.string.account_delete_other_body else Res.string.account_delete_failed_body,
                ),
            )
        }
        TextAction(
            text = stringResource(if (state.deleting) Res.string.account_deleting else Res.string.account_delete),
            onClick = { confirmDelete = true },
            icon = BestIdIcons.Delete,
            loading = state.deleting,
            destructive = true,
        )

        if (confirmDelete) {
            val body = stringResource(Res.string.account_delete_body, provider)
            val pets = stringResource(Res.string.account_delete_pets, state.pets.joinToString { it.name })
            ConfirmSheet(
                title = stringResource(Res.string.account_delete_title),
                body = if (state.pets.isEmpty()) body else "$body\n\n$pets",
                confirmText = stringResource(Res.string.account_delete),
                dismissText = stringResource(Res.string.account_delete_keep),
                destructive = true,
                onConfirm = {
                    confirmDelete = false
                    viewModel.delete(source)
                },
                onDismiss = { confirmDelete = false },
            )
        }
    }
}
