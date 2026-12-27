package com.bestid.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.bestid.core.designsystem.component.AlertCard
import com.bestid.core.designsystem.component.ProviderBrand
import com.bestid.core.designsystem.component.ProviderButton
import com.bestid.core.designsystem.theme.BestIdTheme
import com.bestid.core.domain.port.Account
import com.bestid.core.domain.port.Accounts
import com.bestid.core.domain.port.IdentitySource
import com.bestid.core.domain.port.OtherProviderException
import com.bestid.core.domain.port.SignInProvider
import com.bestid.core.ui.resources.Res
import com.bestid.core.ui.resources.sign_in_apple
import com.bestid.core.ui.resources.sign_in_connecting
import com.bestid.core.ui.resources.sign_in_failed_body
import com.bestid.core.ui.resources.sign_in_failed_title
import com.bestid.core.ui.resources.sign_in_google
import com.bestid.core.ui.resources.sign_in_other_body
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

enum class SignInProblem { FAILED, OTHER_PROVIDER }

/** [asking] es el proveedor cuya hoja está abierta. */
data class SignInState(val asking: SignInProvider? = null, val problem: SignInProblem? = null)

/** Entrar con Apple o Google (D66): lo comparten la Bienvenida y Ajustes. */
class SignInViewModel(private val accounts: Accounts) : ViewModel() {
    private val _state = MutableStateFlow(SignInState())
    val state: StateFlow<SignInState> = _state.asStateFlow()

    /** `null` como invitado. */
    val account: StateFlow<Account?> = accounts.account.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun signIn(source: IdentitySource, provider: SignInProvider) {
        if (_state.value.asking != null) return
        _state.value = SignInState(asking = provider)
        viewModelScope.launch {
            // Cerrar la hoja no es un error: vuelve a los botones sin decir nada.
            val result = attempt { source.ask(provider)?.let { accounts.signIn(it) } }
            _state.value = SignInState(
                problem = result.exceptionOrNull()?.let { if (it is OtherProviderException) SignInProblem.OTHER_PROVIDER else SignInProblem.FAILED },
            )
        }
    }
}

val uiModule = module { viewModelOf(::SignInViewModel) }

fun SignInProvider.brand(): ProviderBrand = when (this) {
    SignInProvider.APPLE -> ProviderBrand.APPLE
    SignInProvider.GOOGLE -> ProviderBrand.GOOGLE
}

/** Los botones de los proveedores de [source] y, si no se pudo entrar, el porqué. */
@Composable
fun SignInButtons(source: IdentitySource, viewModel: SignInViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(modifier, verticalArrangement = Arrangement.spacedBy(BestIdTheme.spacing.sm)) {
        state.problem?.let { problem ->
            ProblemCard(
                stringResource(Res.string.sign_in_failed_title),
                stringResource(if (problem == SignInProblem.OTHER_PROVIDER) Res.string.sign_in_other_body else Res.string.sign_in_failed_body),
            )
        }
        source.providers.forEach { provider ->
            val asking = state.asking == provider
            ProviderButton(
                brand = provider.brand(),
                text = stringResource(
                    when {
                        asking -> Res.string.sign_in_connecting
                        provider == SignInProvider.APPLE -> Res.string.sign_in_apple
                        else -> Res.string.sign_in_google
                    },
                ),
                onClick = { viewModel.signIn(source, provider) },
                enabled = state.asking == null,
                loading = asking,
            )
        }
    }
}

/** Aviso con título que el lector de pantalla lee al aparecer. */
@Composable
fun ProblemCard(title: String, body: String) {
    AlertCard(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        Text(title, style = BestIdTheme.typography.bodyStrong)
        Text(body, style = BestIdTheme.typography.support)
    }
}
