package com.amptest.amp.ui.payment.ui.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.amptest.amp.ui.payment.ui.viewmodel.PaymentUiState
import com.amptest.amp.ui.payment.ui.viewmodel.PaymentViewModel

@Composable
fun PaymentScreen(
    viewModel: PaymentViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (uiState) {
                is PaymentUiState.Start -> StartPurchase(onStart = { viewModel.start() })
                is PaymentUiState.AmountEntry -> AmountEntry(
                    onSubmit = { amt -> viewModel.onAmountEntered(amt) },
                    onCancel = { viewModel.cancel() },
                )
                is PaymentUiState.CardEntry -> CardEntry(
                    onSuccess = { viewModel.onCardOutcome(true) },
                    onError = { viewModel.onCardOutcome(false) },
                    onCancel = { viewModel.cancel() }
                )
                is PaymentUiState.Authorization -> Authorization(
                    onShown = { viewModel.beginAuthorization() },
                    onCancel = { viewModel.cancel() }
                )
                is PaymentUiState.ResultCompleted -> ResultScreen(
                    message = "Payment Completed",
                    onDone = { viewModel.reset() }
                )
                is PaymentUiState.ResultDeclined -> ResultScreen(
                    message = "Payment Declined",
                    onDone = { viewModel.reset() }
                )
                is PaymentUiState.ResultFailed -> ResultScreen(
                    message = "Payment Failed",
                    onDone = { viewModel.reset() }
                )
            }
        }
    }
}
