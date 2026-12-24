package com.bestid.core.ui

import com.bestid.core.domain.FakeAccounts
import com.bestid.core.domain.FakeIdentitySource
import com.bestid.core.domain.port.OtherProviderException
import com.bestid.core.domain.port.SignInProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** Entrar (D66): cerrar la hoja no es un error, y si falla se sigue como invitado con el porqué. */
@OptIn(ExperimentalCoroutinesApi::class)
class SignInViewModelTest {
    private val accounts = FakeAccounts()
    private val source = FakeIdentitySource()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun closingTheSheetStaysAsGuestWithoutAProblem() {
        val viewModel = SignInViewModel(accounts)
        source.accepts = false
        viewModel.signIn(source, SignInProvider.GOOGLE)
        assertEquals(SignInState(), viewModel.state.value)
        assertNull(accounts.account.value)
    }

    @Test
    fun aFailureSaysWhyAndTheNextTryClearsIt() {
        val viewModel = SignInViewModel(accounts)
        accounts.failure = OtherProviderException()
        viewModel.signIn(source, SignInProvider.APPLE)
        assertEquals(SignInProblem.OTHER_PROVIDER, viewModel.state.value.problem)

        accounts.failure = IllegalStateException("sin internet")
        viewModel.signIn(source, SignInProvider.APPLE)
        assertEquals(SignInProblem.FAILED, viewModel.state.value.problem)

        accounts.failure = null
        viewModel.signIn(source, SignInProvider.GOOGLE)
        assertEquals(SignInState(), viewModel.state.value)
        assertEquals(SignInProvider.GOOGLE, accounts.account.value?.provider)
    }
}
