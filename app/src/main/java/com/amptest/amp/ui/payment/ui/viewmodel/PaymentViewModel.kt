package com.amptest.amp.ui.payment.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amptest.amp.ui.payment.model.StateMachineConfig
import com.amptest.amp.ui.payment.model.StateNode
import com.amptest.amp.ui.payment.model.FunctionId
import com.amptest.amp.ui.payment.repository.PaymentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.random.Random

@HiltViewModel
class PaymentViewModel @Inject constructor(
    private val repository: PaymentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<PaymentUiState>(PaymentUiState.Start)
    val uiState: StateFlow<PaymentUiState> = _uiState

    private var config: StateMachineConfig? = null
    private var stateNameToNode: Map<String, StateNode> = emptyMap()
    private var currentNode: StateNode? = null

    private var enteredAmountCents: Long? = null

    fun start() {
        if (config == null) {
            loadConfig()
        }
        // Begin at the first state from the JSON, which is AMOUNT_ENTRY
        currentNode = config?.states?.firstOrNull()
        updateUiForCurrentNode()
    }

    fun reset() {
        currentNode = null
        enteredAmountCents = null
        _uiState.value = PaymentUiState.Start
    }

    fun cancel() {
        reset()
    }

    fun onAmountEntered(amountText: String) {
        val cents = parseAmountToCents(amountText)
        if (cents == null || cents <= 0) {
            // Treat as error, follow errorState
            transition(success = false)
            return
        }
        enteredAmountCents = cents
        // Simulated function call by name: "enterAmount"
        transition(success = true)
    }

    fun onCardOutcome(success: Boolean) {
        // Simulated function call by name: "readCard"
        transition(success)
    }

    fun beginAuthorization() {
        // Only run if we are on AUTHORIZATION node
        val node = currentNode ?: return
        if (FunctionId.from(node.function) != FunctionId.AUTHORIZE_PAYMENT) return

        viewModelScope.launch {
            delay(1200)
            // simulate success value
            // success if random generated value is less than 75 else failed
            val success = Random.nextInt(100) < 75
            transition(success)
        }
    }

    private fun loadConfig() {
        val loaded = repository.loadStateMachineFromAssets()
        config = loaded
        stateNameToNode = loaded.states.associateBy { it.name }
    }

    private fun transition(success: Boolean) {
        val node = currentNode ?: return
        val nextName = if (success) node.nextState else node.errorState
        if (nextName == null) {
            // Terminal state without next/error; return to start
            reset()
            return
        }
        currentNode = stateNameToNode[nextName]
        updateUiForCurrentNode()
    }

    private fun updateUiForCurrentNode() {
        val node = currentNode
        if (node == null) {
            _uiState.value = PaymentUiState.Start
            return
        }
        when (FunctionId.from(node.function)) {
            FunctionId.ENTER_AMOUNT -> _uiState.value = PaymentUiState.AmountEntry
            FunctionId.READ_CARD -> _uiState.value = PaymentUiState.CardEntry
            FunctionId.AUTHORIZE_PAYMENT -> _uiState.value = PaymentUiState.Authorization
            FunctionId.COMPLETE -> _uiState.value = PaymentUiState.ResultCompleted
            FunctionId.DECLINE -> _uiState.value = PaymentUiState.ResultDeclined
            FunctionId.FAIL -> _uiState.value = PaymentUiState.ResultFailed
            null -> _uiState.value = PaymentUiState.Start
        }
    }

    private fun parseAmountToCents(text: String): Long? {
        val sanitized = text.trim().replace(",", "")
        return sanitized.toDoubleOrNull()?.let { (it * 100).toLong() }
    }

}

sealed class PaymentUiState {
    data object Start : PaymentUiState()
    data object AmountEntry : PaymentUiState()
    data object CardEntry : PaymentUiState()
    data object Authorization : PaymentUiState()
    data object ResultCompleted : PaymentUiState()
    data object ResultDeclined : PaymentUiState()
    data object ResultFailed : PaymentUiState()
}


