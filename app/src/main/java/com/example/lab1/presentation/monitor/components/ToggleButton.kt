package com.example.lab1.presentation.monitor.components

import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab1.presentation.theme.SafeBoxTheme

/** A filled button means "on"; a tap sends the opposite value. */
@Composable
fun ToggleButton(label: String, isOn: Boolean, onToggle: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    if (isOn) {
        Button(
            onClick = { onToggle(false) },
            modifier = modifier,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) { Text("$label ON") }
    } else {
        OutlinedButton(onClick = { onToggle(true) }, modifier = modifier) { Text("$label OFF") }
    }
}

@Preview(showBackground = true)
@Composable
private fun ToggleButtonOnPreview() {
    SafeBoxTheme { ToggleButton("Siren", isOn = true, onToggle = {}) }
}

@Preview(showBackground = true)
@Composable
private fun ToggleButtonOffPreview() {
    SafeBoxTheme { ToggleButton("Siren", isOn = false, onToggle = {}) }
}
