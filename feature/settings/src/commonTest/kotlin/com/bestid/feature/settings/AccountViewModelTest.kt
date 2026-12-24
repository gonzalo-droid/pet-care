package com.bestid.feature.settings

import app.cash.turbine.test
import com.bestid.core.domain.FakeAccounts
import com.bestid.core.domain.FakeBackupSettings
import com.bestid.core.domain.FakeIdentitySource
import com.bestid.core.domain.FakePetRepository
import com.bestid.core.domain.FakeSelectedPetStore
import com.bestid.core.domain.port.Account
import com.bestid.core.domain.port.OtherAccountException
import com.bestid.core.domain.port.SignInProvider
import com.bestid.core.domain.usecase.ObserveLastBackup
import com.bestid.core.domain.usecase.ObservePets
import com.bestid.core.domain.usecase.SelectPet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

/** Eliminar la cuenta (D66): solo con la confirmación del proveedor, y si falla la cuenta sigue. */
@OptIn(ExperimentalCoroutinesApi::class)
class AccountViewModelTest {
    private val accounts = FakeAccounts(Account("uid-1", SignInProvider.APPLE, "Carla", "carla@ejemplo.com"))
    private val source = FakeIdentitySource()
    private val pets = FakePetRepository()

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel() =
        AccountViewModel(accounts, ObservePets(pets), ObserveLastBackup(FakeBackupSettings()), SelectPet(FakeSelectedPetStore()))

    @Test
    fun deletesOnlyAfterTheProviderConfirms() = runTest {
        val viewModel = viewModel()
        viewModel.state.test {
            source.accepts = false
            viewModel.delete(source)
            assertNotNull(accounts.account.value, "Cerrar la hoja no elimina nada")
            assertNull(expectMostRecentItem().problem)

            source.accepts = true
            viewModel.delete(source)
            assertNull(accounts.account.value)
            assertEquals(AccountState(loaded = true), expectMostRecentItem())
        }
    }

    @Test
    fun aFailureKeepsTheAccountAndSaysWhy() = runTest {
        val viewModel = viewModel()
        viewModel.state.test {
            accounts.failure = OtherAccountException()
            viewModel.delete(source)
            assertEquals(DeleteAccountProblem.OTHER_ACCOUNT, expectMostRecentItem().problem)

            accounts.failure = IllegalStateException("sin internet")
            viewModel.delete(source)
            val last = expectMostRecentItem()
            assertEquals(DeleteAccountProblem.FAILED, last.problem)
            assertNotNull(last.account)
        }
    }
}
