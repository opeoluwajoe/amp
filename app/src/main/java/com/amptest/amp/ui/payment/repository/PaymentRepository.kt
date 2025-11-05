package com.amptest.amp.ui.payment.repository

import android.content.Context
import com.amptest.amp.ui.payment.model.StateMachineConfig
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class PaymentRepository @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val gson: Gson
) {
    fun loadStateMachineFromAssets(fileName: String = "payment_state_machine.json"): StateMachineConfig {
        val json = appContext.assets.open(fileName).bufferedReader().use { it.readText() }
        return gson.fromJson(json, StateMachineConfig::class.java)
    }
}


