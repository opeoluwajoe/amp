package com.amptest.amp.ui.payment.model

data class StateMachineConfig(
    val commandName: String,
    val states: List<StateNode>
)

data class StateNode(
    val name: String,
    val function: String,
    val nextState: String? = null,
    val errorState: String? = null
)

enum class FunctionId(val id: String) {
    ENTER_AMOUNT("enterAmount"),
    READ_CARD("readCard"),
    AUTHORIZE_PAYMENT("authorizePayment"),
    COMPLETE("complete"),
    DECLINE("decline"),
    FAIL("fail");

    companion object {
        fun from(value: String): FunctionId? = entries.firstOrNull { it.id == value }
    }
}


