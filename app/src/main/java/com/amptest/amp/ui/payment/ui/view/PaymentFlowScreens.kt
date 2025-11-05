package com.amptest.amp.ui.payment.ui.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun StartPurchase(onStart: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Start Purchase")
        Spacer(modifier = Modifier.height(12.dp))
        Button(onClick = onStart) { Text("Begin") }
    }
}

@Composable
fun AmountEntry(onSubmit: (String) -> Unit, onCancel: () -> Unit) {
    val (amount, setAmount) = remember { mutableStateOf("") }
    val isValid = remember(amount) {
        amount.trim().isNotEmpty() && amount.trim() != "0"
    }

    Text("Enter Amount")
    Spacer(modifier = Modifier.height(8.dp))
    OutlinedTextField(
        value = amount,
        onValueChange = setAmount,
        label = { Text("Amount e.g. 12.34") },
        modifier = Modifier.fillMaxWidth(),
    )
    Spacer(modifier = Modifier.height(16.dp))
    Button(
        onClick = { onSubmit(amount) },
        enabled = isValid)
    { Text("Continue") }
    Button(
        onClick = onCancel
    ) { Text("Cancel") }
}

@Composable
fun CardEntry(onSuccess: () -> Unit, onError: () -> Unit, onCancel: () -> Unit) {
    Text("Card Entry")
    Spacer(modifier = Modifier.height(12.dp),)
    Button(onClick = onSuccess) { Text("Card Entered") }
    Spacer(modifier = Modifier.height(8.dp))
    Button(onClick = onError) { Text("Card Rejected") }
    Spacer(modifier = Modifier.height(8.dp))
    Button(onClick = onCancel) { Text("Cancel") }
}

@Composable
fun Authorization(onShown: () -> Unit, onCancel: () -> Unit) {
    LaunchedEffect(Unit) { onShown() }
    Text("Authorizing...")
    Spacer(modifier = Modifier.height(12.dp))
    CircularProgressIndicator()
    Spacer(modifier = Modifier.height(8.dp))
    Button(onClick = onCancel) { Text("Cancel") }
}

@Composable
fun ResultScreen(message: String, onDone: () -> Unit) {
    Text(message)
    Spacer(modifier = Modifier.height(12.dp))
    Button(onClick = onDone) { Text("New Purchase") }
}


