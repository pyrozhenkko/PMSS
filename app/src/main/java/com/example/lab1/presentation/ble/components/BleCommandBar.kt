package com.example.lab1.presentation.ble.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab1.domain.model.BleProtocol
import com.example.lab1.presentation.ble.BleAction
import com.example.lab1.presentation.theme.SafeBoxTheme

/** The commands of the virtual lock and the Disconnect button; the row scrolls if it does not fit. */
@Composable
fun BleCommandBar(onAction: (BleAction) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        BleProtocol.COMMANDS.forEach { command ->
            OutlinedButton(onClick = { onAction(BleAction.SendCommand(command)) }) { Text(command) }
        }
        OutlinedButton(onClick = { onAction(BleAction.Disconnect) }) { Text("Disconnect") }
    }
}

@Preview(showBackground = true)
@Composable
private fun BleCommandBarPreview() {
    SafeBoxTheme { BleCommandBar(onAction = {}) }
}
