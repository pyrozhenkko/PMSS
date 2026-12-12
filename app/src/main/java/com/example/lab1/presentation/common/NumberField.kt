package com.example.lab1.presentation.common

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import com.example.lab1.domain.validation.NumberInput
import com.example.lab1.presentation.theme.SafeBoxTheme

/**
 * A text field for a number. Whatever the user types or pastes is filtered first (digits and one separator,
 * a limited length), so nothing but a number can get into the State; [error] shows why a value is rejected.
 */
@Composable
fun NumberField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    unit: String? = null,
    allowDecimal: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            onValueChange(if (allowDecimal) NumberInput.filterDecimal(raw) else NumberInput.filterInteger(raw))
        },
        label = { Text(label) },
        suffix = unit?.let { { Text(it) } },
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (allowDecimal) KeyboardType.Decimal else KeyboardType.Number
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Preview(showBackground = true)
@Composable
private fun NumberFieldPreview() {
    SafeBoxTheme {
        NumberField(value = "1500", onValueChange = {}, label = "Opening threshold", unit = "lux", error = "Allowed range: 1 to 1000 lux")
    }
}
