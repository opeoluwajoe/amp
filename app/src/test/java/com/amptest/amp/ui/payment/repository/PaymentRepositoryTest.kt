package com.amptest.amp.ui.payment.repository

import android.content.Context
import android.content.res.AssetManager
import com.google.common.truth.Truth.assertThat
import com.google.gson.Gson
import io.mockk.every
import io.mockk.mockk
import org.junit.Test
import java.io.ByteArrayInputStream

class PaymentRepositoryTest {

    @Test
    fun `loadStateMachineFromAssets parses json into config`() {
        val json = """
            {
              "commandName": "purchase",
              "states": [
                { "name": "AMOUNT_ENTRY", "function": "enterAmount", "nextState": "CARD_ENTRY", "errorState": "FAILED" },
                { "name": "CARD_ENTRY", "function": "readCard", "nextState": "AUTHORIZATION", "errorState": "FAILED" },
                { "name": "AUTHORIZATION", "function": "authorizePayment", "nextState": "COMPLETED", "errorState": "DECLINED" },
                { "name": "COMPLETED", "function": "complete" },
                { "name": "DECLINED", "function": "decline" },
                { "name": "FAILED", "function": "fail" }
              ]
            }
        """.trimIndent()

        val assets = mockk<AssetManager>()
        every { assets.open("payment_state_machine.json") } returns ByteArrayInputStream(json.toByteArray())

        val context = mockk<Context>()
        every { context.assets } returns assets

        val repo = PaymentRepository(context, Gson())

        val config = repo.loadStateMachineFromAssets()
        assertThat(config.commandName).isEqualTo("purchase")
        assertThat(config.states).hasSize(6)
        assertThat(config.states.first().name).isEqualTo("AMOUNT_ENTRY")
        assertThat(config.states.first().function).isEqualTo("enterAmount")
        assertThat(config.states.first().nextState).isEqualTo("CARD_ENTRY")
    }
}


