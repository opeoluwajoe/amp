package com.amptest.amp.ui.payment.ui.viewmodel

import com.amptest.amp.testing.MainDispatcherRule
import com.amptest.amp.ui.payment.model.StateMachineConfig
import com.amptest.amp.ui.payment.model.StateNode
import com.amptest.amp.ui.payment.repository.PaymentRepository
import com.google.common.truth.Truth.assertThat
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkObject
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Rule
import org.junit.Test
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun config(): StateMachineConfig = StateMachineConfig(
        commandName = "purchase",
        states = listOf(
            StateNode("AMOUNT_ENTRY", "enterAmount", nextState = "CARD_ENTRY", errorState = "FAILED"),
            StateNode("CARD_ENTRY", "readCard", nextState = "AUTHORIZATION", errorState = "FAILED"),
            StateNode("AUTHORIZATION", "authorizePayment", nextState = "COMPLETED", errorState = "DECLINED"),
            StateNode("COMPLETED", "complete"),
            StateNode("DECLINED", "decline"),
            StateNode("FAILED", "fail")
        )
    )

    @After
    fun tearDown() {
        // in case object mocking happened
        runCatching { unmockkObject(Random) }
    }

    @Test
    fun `start moves to AmountEntry`() = runTest {
        val repo = mockk<PaymentRepository>()
        every { repo.loadStateMachineFromAssets(any()) } returns config()

        val vm = PaymentViewModel(repo)
        vm.start()
        assertThat(vm.uiState.value).isInstanceOf(PaymentUiState.AmountEntry::class.java)
    }

    @Test
    fun `invalid amount goes to failed`() = runTest {
        val repo = mockk<PaymentRepository>()
        every { repo.loadStateMachineFromAssets(any()) } returns config()

        val vm = PaymentViewModel(repo)
        vm.start()
        vm.onAmountEntered("0")
        assertThat(vm.uiState.value).isInstanceOf(PaymentUiState.ResultFailed::class.java)
    }

    @Test
    fun `valid amount moves to card entry`() = runTest {
        val repo = mockk<PaymentRepository>()
        every { repo.loadStateMachineFromAssets(any()) } returns config()

        val vm = PaymentViewModel(repo)
        vm.start()
        vm.onAmountEntered("12.34")
        assertThat(vm.uiState.value).isInstanceOf(PaymentUiState.CardEntry::class.java)
    }

    @Test
    fun `card error leads to failed`() = runTest {
        val repo = mockk<PaymentRepository>()
        every { repo.loadStateMachineFromAssets(any()) } returns config()

        val vm = PaymentViewModel(repo)
        vm.start()
        vm.onAmountEntered("10.00")
        vm.onCardOutcome(false)
        assertThat(vm.uiState.value).isInstanceOf(PaymentUiState.ResultFailed::class.java)
    }

    @Test
    fun `card success leads to authorization then completed when approved`() = runTest {
        val repo = mockk<PaymentRepository>()
        every { repo.loadStateMachineFromAssets(any()) } returns config()

        mockkObject(Random)
        every { Random.nextInt(100) } returns 10 // success (< 75)

        val vm = PaymentViewModel(repo)
        vm.start()
        vm.onAmountEntered("15.00")
        vm.onCardOutcome(true)

        // Now at Authorization
        assertThat(vm.uiState.value).isInstanceOf(PaymentUiState.Authorization::class.java)

        vm.beginAuthorization()
        advanceTimeBy(1300)

        assertThat(vm.uiState.value).isInstanceOf(PaymentUiState.ResultCompleted::class.java)
    }

    @Test
    fun `card success leads to authorization then declined when not approved`() = runTest {
        val repo = mockk<PaymentRepository>()
        every { repo.loadStateMachineFromAssets(any()) } returns config()

        mockkObject(Random)
        every { Random.nextInt(100) } returns 95 // failure (>= 75)

        val vm = PaymentViewModel(repo)
        vm.start()
        vm.onAmountEntered("20.00")
        vm.onCardOutcome(true)

        assertThat(vm.uiState.value).isInstanceOf(PaymentUiState.Authorization::class.java)

        vm.beginAuthorization()
        advanceTimeBy(1300)

        assertThat(vm.uiState.value).isInstanceOf(PaymentUiState.ResultDeclined::class.java)
    }

    @Test
    fun `cancel returns to start from any state`() = runTest {
        val repo = mockk<PaymentRepository>()
        every { repo.loadStateMachineFromAssets(any()) } returns config()

        val vm = PaymentViewModel(repo)
        vm.start()
        vm.onAmountEntered("5.00")
        vm.cancel()
        assertThat(vm.uiState.value).isInstanceOf(PaymentUiState.Start::class.java)
    }
}


